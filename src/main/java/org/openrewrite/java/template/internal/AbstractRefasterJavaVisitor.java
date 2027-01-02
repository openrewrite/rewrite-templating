/*
 * Copyright 2023 the original author or authors.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * https://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.openrewrite.java.template.internal;

import org.jspecify.annotations.Nullable;
import org.openrewrite.Cursor;
import org.openrewrite.ExecutionContext;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.UseStaticImport;
import org.openrewrite.java.cleanup.SimplifyBooleanExpressionVisitor;
import org.openrewrite.java.cleanup.UnnecessaryParenthesesVisitor;
import org.openrewrite.java.service.ImportService;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.Flag;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaSourceFile;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.MethodCall;
import org.openrewrite.java.tree.TypeUtils;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static java.util.Objects.requireNonNull;
import static org.openrewrite.java.MethodMatcher.methodPattern;

@SuppressWarnings("unused")
public abstract class AbstractRefasterJavaVisitor extends JavaVisitor<ExecutionContext> {

    protected static boolean hasArgumentCount(MethodCall call, int count) {
        List<Expression> args = call.getArguments();
        boolean noArguments = args.size() == 1 && args.get(0) instanceof J.Empty;
        return (noArguments ? 0 : args.size()) == count;
    }

    protected static boolean hasLiteralArgument(MethodCall call, int index, @Nullable Object value) {
        List<Expression> args = call.getArguments();
        return index < args.size() && J.Literal.isLiteralValue(args.get(index).unwrap(), value);
    }

    protected static boolean isBinary(Expression expression, J.Binary.Type operator) {
        Expression unwrapped = expression.unwrap();
        return unwrapped instanceof J.Binary && ((J.Binary) unwrapped).getOperator() == operator;
    }

    protected static boolean isUnary(Expression expression, J.Unary.Type operator) {
        Expression unwrapped = expression.unwrap();
        return unwrapped instanceof J.Unary && ((J.Unary) unwrapped).getOperator() == operator;
    }

    protected static boolean isCall(Expression expression, MethodMatcher matcher) {
        return matcher.matches(expression.unwrap());
    }

    protected static boolean isCall(Expression expression, MethodMatcher matcher, int argumentCount) {
        Expression unwrapped = expression.unwrap();
        return matcher.matches(unwrapped) && hasArgumentCount((MethodCall) unwrapped, argumentCount);
    }

    protected static boolean isLiteral(Expression expression, @Nullable Object value) {
        return J.Literal.isLiteralValue(expression.unwrap(), value);
    }

    /**
     * Check whether this element may be removed without a replacement, as an empty after template does.
     * The body of a lambda or an {@code if}, for example, has to stay for the code to compile.
     */
    protected boolean isRemovable() {
        Object parent = getCursor().getParentTreeCursor().getValue();
        return parent instanceof J.Block ||
                parent instanceof JavaSourceFile ||
                parent instanceof J.Case && ((J.Case) parent).getType() == J.Case.Type.Statement;
    }

    /**
     * Check whether the after template's return type is assignable to the target type
     * expected by the surrounding context (e.g., receiver of a chained method call,
     * argument to a method, or right-hand side of an assignment).
     * Returns {@code true} if the replacement is safe: either the context doesn't constrain
     * the type (standalone expression, return statement, etc.) or the after type is assignable
     * to what the context expects. Returns {@code false} if the replacement would break
     * compilation (e.g., a chained method call that doesn't exist on the wider type).
     */
    protected boolean isAssignableToTargetType(String afterTypeFqn) {
        Cursor parentCursor = getCursor().getParentTreeCursor();
        Object parent = parentCursor.getValue();
        Object child = getCursor().getValue();

        if (parent instanceof J.MethodInvocation) {
            J.MethodInvocation mi = (J.MethodInvocation) parent;
            if (mi.getMethodType() == null) {
                return true;
            }
            // Expression is the receiver — the method must exist on the replacement type
            if (mi.getSelect() == child) {
                return TypeUtils.isAssignableTo(afterTypeFqn, mi.getMethodType().getDeclaringType());
            }
            // Expression is an argument — check resolved overload first, then other overloads
            List<Expression> args = mi.getArguments();
            int argIndex = -1;
            for (int i = 0; i < args.size(); i++) {
                if (args.get(i) == child) {
                    argIndex = i;
                    break;
                }
            }
            List<JavaType> parameterTypes = mi.getMethodType().getParameterTypes();
            if (argIndex >= 0 && argIndex < parameterTypes.size()) {
                if (TypeUtils.isAssignableTo(afterTypeFqn, parameterTypes.get(argIndex))) {
                    return true;
                }
                // Check if any other overload on the declaring type accepts the wider type
                JavaType.FullyQualified declaringType = mi.getMethodType().getDeclaringType();
                String methodName = mi.getMethodType().getName();
                for (JavaType.Method method : declaringType.getMethods()) {
                    if (!method.getName().equals(methodName) || method.getParameterTypes().size() != args.size()) {
                        continue;
                    }
                    List<JavaType> paramTypes = method.getParameterTypes();
                    boolean allMatch = true;
                    for (int i = 0; i < args.size(); i++) {
                        JavaType argType = i == argIndex ? JavaType.buildType(afterTypeFqn) : args.get(i).getType();
                        if (argType == null || !TypeUtils.isAssignableTo(paramTypes.get(i), argType)) {
                            allMatch = false;
                            break;
                        }
                    }
                    if (allMatch) {
                        return true;
                    }
                }
                return false;
            }
        } else if (parent instanceof J.Assignment) {
            J.Assignment assignment = (J.Assignment) parent;
            if (assignment.getAssignment() == child) {
                return TypeUtils.isAssignableTo(afterTypeFqn, assignment.getType());
            }
        } else if (parent instanceof J.VariableDeclarations.NamedVariable) {
            J.VariableDeclarations.NamedVariable var = (J.VariableDeclarations.NamedVariable) parent;
            if (var.getInitializer() == child) {
                return TypeUtils.isAssignableTo(afterTypeFqn, var.getType());
            }
        }
        // No constraint from context (standalone expression, return statement, etc.)
        return true;
    }

    /**
     * Check whether any of the expressions matched for type variable operands of {@code ==} or {@code !=} is a
     * primitive value. The template matcher lets {@code any(T)} match primitives, but a primitive operand turns
     * the template's reference comparison into a numeric one, so a rewrite to e.g. {@code isSameAs} would compare
     * boxes by identity.
     */
    protected static boolean anyPrimitive(J... matchedParameters) {
        for (J matched : matchedParameters) {
            if (matched instanceof Expression && isPrimitiveValue(((Expression) matched).getType())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPrimitiveValue(@Nullable JavaType type) {
        if (!(type instanceof JavaType.Primitive)) {
            return false;
        }
        switch ((JavaType.Primitive) type) {
            case String:
            case Null:
            case None:
            case Void:
                return false;
            default:
                return true;
        }
    }

    @SuppressWarnings("SameParameterValue")
    protected J embed(J j, Cursor cursor, ExecutionContext ctx, EmbeddingOption... options) {
        EnumSet<EmbeddingOption> optionsSet = options.length > 0 ? EnumSet.of(options[0], options) :
                EnumSet.noneOf(EmbeddingOption.class);

        maybeRemoveImportsNoLongerReferenced(cursor.<J>getValue(), j);

        TreeVisitor<?, ExecutionContext> visitor;
        if (optionsSet.contains(EmbeddingOption.REMOVE_PARENS) && !getAfterVisit().contains(visitor = new UnnecessaryParenthesesVisitor<>())) {
            doAfterVisit(visitor);
        }
        if (optionsSet.contains(EmbeddingOption.SHORTEN_NAMES)) {
            shortenNames(cursor.getValue(), j);
        }
        if (optionsSet.contains(EmbeddingOption.SIMPLIFY_BOOLEANS)) {
            j = new SimplifyBooleanExpressionVisitor().visitNonNull(j, ctx, cursor.getParentOrThrow());
        }
        if (optionsSet.contains(EmbeddingOption.STATIC_IMPORT_ALWAYS)) {
            for (String methodPattern : findStaticImportPatterns(j, new LinkedHashSet<>())) {
                doAfterVisit(new UseStaticImport(methodPattern).getVisitor());
            }
        }
        return j;
    }

    /**
     * Schedules import removals for the types and static members that the replaced tree referred to and its
     * replacement does not. {@link org.openrewrite.java.RemoveImport} keeps any import still used elsewhere in the file.
     */
    protected void maybeRemoveImportsNoLongerReferenced(J before, @Nullable J after) {
        Set<String> removed = importableReferences(before);
        if (after != null) {
            removed.removeAll(importableReferences(after));
        }
        removed.forEach(this::maybeRemoveImport);
    }

    private static Set<String> importableReferences(J tree) {
        return new JavaIsoVisitor<Set<String>>() {
            @Override
            public J.Identifier visitIdentifier(J.Identifier identifier, Set<String> references) {
                JavaType.Variable field = identifier.getFieldType();
                if (field == null) {
                    addType(TypeUtils.asFullyQualified(identifier.getType()), references);
                } else if (field.hasFlags(Flag.Static) && field.getOwner() instanceof JavaType.FullyQualified) {
                    references.add(((JavaType.FullyQualified) field.getOwner()).getFullyQualifiedName() + "." + field.getName());
                }
                return identifier;
            }

            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, Set<String> references) {
                JavaType.Method methodType = method.getMethodType();
                if (method.getSelect() == null && methodType != null && methodType.hasFlags(Flag.Static)) {
                    references.add(methodType.getDeclaringType().getFullyQualifiedName() + "." + methodType.getName());
                }
                return super.visitMethodInvocation(method, references);
            }

            private void addType(JavaType.@Nullable FullyQualified type, Set<String> references) {
                if (type != null && !(type.getOwningClass() == null && "java.lang".equals(type.getPackageName()))) {
                    references.add(type.getFullyQualifiedName());
                }
            }
        }.reduce(tree, new LinkedHashSet<>());
    }

    /**
     * Shortens the type names in the replacement, except for the types that the replaced tree names in full. The source
     * may do that because the simple name means another type there, such as a nested type of a superclass.
     */
    private void shortenNames(J before, J after) {
        Set<String> keepQualified = new LinkedHashSet<>();
        qualifiedTypeNames(before).forEach(name -> keepQualified.add(qualifiedName(name)));
        ImportService importService = service(ImportService.class);
        if (keepQualified.isEmpty()) {
            doAfterVisit(importService.shortenFullyQualifiedTypeReferencesIn(after));
            return;
        }
        for (J.FieldAccess name : qualifiedTypeNames(after)) {
            if (!keepQualified.contains(qualifiedName(name))) {
                doAfterVisit(importService.shortenFullyQualifiedTypeReferencesIn(name));
            }
        }
    }

    /**
     * The fully qualified names of top-level types in the tree. {@code java.util.Map.Entry} has the one of {@code Map}.
     */
    private static List<J.FieldAccess> qualifiedTypeNames(J tree) {
        return new JavaIsoVisitor<List<J.FieldAccess>>() {
            @Override
            public J.FieldAccess visitFieldAccess(J.FieldAccess fieldAccess, List<J.FieldAccess> names) {
                JavaType.FullyQualified type = TypeUtils.asFullyQualified(fieldAccess.getType());
                if (type != null && type.getOwningClass() == null && fieldAccess.getName().getFieldType() == null &&
                    fieldAccess.getSimpleName().equals(type.getClassName())) {
                    names.add(fieldAccess);
                    return fieldAccess;
                }
                return super.visitFieldAccess(fieldAccess, names);
            }
        }.reduce(tree, new ArrayList<>());
    }

    private static String qualifiedName(J.FieldAccess typeName) {
        return ((JavaType.FullyQualified) requireNonNull(typeName.getType())).getFullyQualifiedName();
    }

    private static Set<String> findStaticImportPatterns(J j, Set<String> found) {
        if (j instanceof J.MethodInvocation) {
            J.MethodInvocation mi = (J.MethodInvocation) j;
            if (mi.getSelect() != null && mi.getMethodType() != null && mi.getMethodType().hasFlags(Flag.Static)) {
                found.add(methodPattern(mi.getMethodType()));
            }
            if (mi.getSelect() != null) {
                findStaticImportPatterns(mi.getSelect(), found);
            }
            for (Expression argument : mi.getArguments()) {
                findStaticImportPatterns(argument, found);
            }
        }
        return found;
    }

    public enum EmbeddingOption {
        SHORTEN_NAMES,
        SIMPLIFY_BOOLEANS,
        STATIC_IMPORT_ALWAYS,
        REMOVE_PARENS,
    }
}
