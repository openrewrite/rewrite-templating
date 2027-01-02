/*
 * Copyright 2025 the original author or authors.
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
package org.openrewrite.java.template.processor;

import com.sun.tools.javac.code.*;
import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.tree.TreeScanner;
import com.sun.tools.javac.util.Name;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.lang.model.element.NestingKind;
import javax.tools.JavaFileObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.*;
import java.util.function.Consumer;

import static java.util.stream.Collectors.*;
import static org.openrewrite.java.template.internal.StringUtils.indent;
import static org.openrewrite.java.template.internal.StringUtils.indentNewLine;
import static org.openrewrite.java.template.processor.RefasterTemplateProcessor.*;

class RecipeWriter {
    private static final String GENERATOR_NAME = RefasterTemplateProcessor.class.getName();
    private static final String USE_IMPORT_POLICY = "com.google.errorprone.refaster.annotation.UseImportPolicy";
    private static final Precondition NOT_REFASTER_TEMPLATE = new Precondition.Not(
            new Precondition.Rule("new UsesType<>(\"com.google.errorprone.refaster.annotation.BeforeTemplate\", true)")
    );
    private static final Precondition NOT_SEMANTICS = new Precondition.Not(
            new Precondition.Rule("new UsesType<>(\"org.openrewrite.java.template.Semantics\", true)")
    );

    private final JavacProcessingEnvironment processingEnv;
    private final JCTree.JCCompilationUnit cu;
    private boolean anySearchRecipe;
    private boolean anyMethodMatcher;

    private final Map<String, String> recipes = new LinkedHashMap<>();

    public RecipeWriter(JavacProcessingEnvironment processingEnv, JCTree.JCCompilationUnit cu) {
        this.processingEnv = processingEnv;
        this.cu = cu;
    }

    private String escapeTemplate(JCTree.JCClassDecl classDecl) {
        TreeMaker treeMaker = TreeMaker.instance(processingEnv.getContext()).forToplevel(cu);
        List<JCTree> membersWithoutConstructor = classDecl.getMembers().stream()
                .filter(m -> !(m instanceof JCTree.JCMethodDecl && ((JCTree.JCMethodDecl) m).name.contentEquals("<init>")))
                .collect(toList());
        return treeMaker.ClassDef(
                        classDecl.mods,
                        classDecl.name,
                        classDecl.typarams,
                        classDecl.extending,
                        classDecl.implementing,
                        com.sun.tools.javac.util.List.from(membersWithoutConstructor))
                .toString()
                .trim()
                .replace("@BeforeTemplate()", "@BeforeTemplate")
                .replace("@AfterTemplate()", "@AfterTemplate")
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replaceAll("\\R", "\\\\n");
    }

    private static String escapeJava(String input) {
        // List copied from org.apache.commons.lang3.StringEscapeUtils.escapeJava(String)
        // Missing JavaUnicodeEscaper.outsideOf(32, 0x7f)
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\n", "\\n")
                .replace("\t", "\\t")
                .replace("\f", "\\f")
                .replace("\r", "\\r");
    }

    private static String matchParameters(Map<Name, Integer> beforeParameters, Map<Name, Integer> afterParameters) {
        return afterParameters.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .map(e -> beforeParameters.get(e.getKey()))
                .map(e -> "matcher.parameter(" + e + ")")
                .collect(joining(", "));
    }

    public void writeRecipeForClassDeclaration(JCTree.JCClassDecl classDecl, @Nullable RuleDescriptor descriptor) {
        if (descriptor != null) {
            collectRecipes(classDecl, descriptor);
        }
        if (classDecl.sym != null && classDecl.sym.getNestingKind() == NestingKind.TOP_LEVEL && !recipes.isEmpty()) {
            boolean outerClassRequired = descriptor == null;
            writeRecipeClass(classDecl, outerClassRequired, descriptor);
        }
    }

    private void collectRecipes(JCTree.JCClassDecl classDecl, RuleDescriptor descriptor) {
        if (descriptor.afterTemplate == null) {
            anySearchRecipe = true;
        }

        Map<String, TemplateDescriptor> beforeTemplates = deduplicateTemplateNames(descriptor.beforeTemplates);
        String recipeName = classDecl.sym.fullname.toString() + "Recipe";
        recipeName = recipeName.substring(recipeName.lastIndexOf('.') + 1);
        recipes.put(recipeName, buildRecipeClassSource(classDecl, descriptor, beforeTemplates));
    }

    private static Map<String, TemplateDescriptor> deduplicateTemplateNames(List<TemplateDescriptor> beforeTemplates) {
        Map<String, TemplateDescriptor> result = new LinkedHashMap<>();
        for (TemplateDescriptor templ : beforeTemplates) {
            String name = templ.method.name.toString();
            if (result.containsKey(name)) {
                String base = name;
                for (int i = 0; ; i++) {
                    name = base + i;
                    if (!result.containsKey(name)) {
                        break;
                    }
                }
            }
            result.put(name, templ);
        }
        return result;
    }

    private String buildRecipeClassSource(
            JCTree.JCClassDecl classDecl,
            RuleDescriptor descriptor,
            Map<String, TemplateDescriptor> beforeTemplates) {
        String templateFqn = classDecl.sym.fullname.toString() + "Recipe";
        String escapedTemplateCode = escapeTemplate(classDecl);
        StringBuilder recipe = new StringBuilder();
        Symbol.PackageSymbol pkg = classDecl.sym.packge();
        String typeName = classDecl.sym.fullname.toString();
        String refasterRuleClassName = pkg.isUnnamed() ? typeName : typeName.substring(pkg.fullname.length() + 1);
        recipe.append("/**\n * OpenRewrite recipe created for Refaster template {@code ").append(refasterRuleClassName).append("}.\n */\n");
        String recipeName = templateFqn.substring(templateFqn.lastIndexOf('.') + 1);
        recipe.append("@SuppressWarnings(\"all\")\n");
        recipe.append("@NullMarked\n");
        if (descriptor.classDecl.sym.outermostClass() == classDecl.sym) {
            recipe.append("@Generated(\"").append(GENERATOR_NAME).append("\")\n");
            recipe.append("public class ");
        } else {
            recipe.append("public static class ");
        }
        recipe.append(recipeName).append(" extends Recipe {\n\n");
        int constantsPosition = recipe.length();
        recipe.append("    /**\n");
        recipe.append("     * Instantiates a new instance.\n");
        recipe.append("     */\n");
        recipe.append("    public ").append(recipeName).append("() {}\n\n");
        recipe.append(recipeDescriptor(classDecl, descriptor,
                "Refaster template `" + refasterRuleClassName + '`',
                "Recipe created for the following Refaster template:\\n```java\\n" + escapedTemplateCode + "\\n```\\n."
        ));
        recipe.append("    @Override\n");
        recipe.append("    public TreeVisitor<?, ExecutionContext> getVisitor() {\n");

        MethodMatcherConstants methodMatchers = new MethodMatcherConstants();
        String javaVisitor = newAbstractRefasterJavaVisitor(beforeTemplates, descriptor, methodMatchers);

        Precondition preconditions = generatePreconditions(descriptor.beforeTemplates, methodMatchers);
        Precondition allPreconditions;
        if (preconditions == null) {
            allPreconditions = new Precondition.And(NOT_REFASTER_TEMPLATE, NOT_SEMANTICS);
        } else if (preconditions instanceof Precondition.And) {
            allPreconditions = ((Precondition.And) preconditions)
                    .addPrecondition(NOT_REFASTER_TEMPLATE)
                    .addPrecondition(NOT_SEMANTICS);
        } else {
            allPreconditions = new Precondition.And(preconditions, NOT_REFASTER_TEMPLATE, NOT_SEMANTICS);
        }
        recipe.append(String.format("        JavaVisitor<ExecutionContext> javaVisitor = %s;\n", javaVisitor));
        recipe.append("        return Preconditions.check(\n");
        recipe.append(indent(allPreconditions.toString(), 16)).append(",\n");
        recipe.append("                javaVisitor\n");
        recipe.append("        );\n");
        recipe.append("    }\n");
        recipe.append("}\n");
        if (!methodMatchers.isEmpty()) {
            anyMethodMatcher = true;
            recipe.insert(constantsPosition, methodMatchers.declarations());
        }
        return recipe.toString();
    }

    private void writeRecipeClass(
            JCTree.JCClassDecl classDecl,
            boolean outerClassRequired,
            @Nullable RuleDescriptor descriptor) {
        try {
            Symbol.PackageSymbol pkg = classDecl.sym.packge();
            String inputOuterFQN = outerClassRequired ? classDecl.sym.fullname.toString() : descriptor.classDecl.sym.fullname.toString();
            String className = inputOuterFQN + (outerClassRequired ? "Recipes" : "Recipe");
            JavaFileObject builderFile = processingEnv.getFiler().createSourceFile(className);

            try (Writer out = new BufferedWriter(builderFile.openWriter())) {
                if (!pkg.isUnnamed()) {
                    out.write("package " + pkg.fullname + ";\n");
                    out.write("\n");
                }
                writeImports(out);

                if (outerClassRequired) {
                    out.write("/**\n * OpenRewrite recipes created for Refaster template {@code " + inputOuterFQN + "}.\n */\n");
                    String outerClassName = className.substring(className.lastIndexOf('.') + 1);
                    out.write("@SuppressWarnings(\"all\")\n");
                    out.write("@Generated(\"" + GENERATOR_NAME + "\")\n");
                    out.write("public class " + outerClassName + " extends Recipe {\n");
                    out.write("    /**\n");
                    out.write("     * Instantiates a new instance.\n"); // For -Xdoclint
                    out.write("     */\n");
                    out.write("    public " + outerClassName + "() {}\n\n");
                    out.write(recipeDescriptor(classDecl, descriptor,
                            String.format("`%s` Refaster recipes", inputOuterFQN.substring(inputOuterFQN.lastIndexOf('.') + 1)),
                            String.format("Refaster template recipes for `%s`.", inputOuterFQN)));
                    String recipesAsList = recipes.keySet().stream()
                            .map(r -> "                new " + r.substring(r.lastIndexOf('.') + 1) + "()")
                            .collect(joining(",\n"));
                    out.write(
                            "    @Override\n" +
                                    "    public List<Recipe> getRecipeList() {\n" +
                                    "        return Arrays.asList(\n" +
                                    recipesAsList + '\n' +
                                    "        );\n" +
                                    "    }\n\n");

                    for (String r : recipes.values()) {
                        out.write(r.replaceAll("(?m)^(.+)$", "    $1"));
                        out.write('\n');
                    }
                    out.write("}\n");
                } else {
                    for (String r : recipes.values()) {
                        out.write(r);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void writeImports(Writer out) throws IOException {
        // Pass in `-Arewrite.generatedAnnotation=jakarta.annotation.Generated` to override the default
        String generatedAnnotation = processingEnv.getOptions().get(REWRITE_GENERATED_ANNOTATION);
        if (generatedAnnotation == null) {
            generatedAnnotation = "javax.annotation.Generated";
        }

        out.write("import org.jspecify.annotations.NullMarked;\n");
        out.write("import org.openrewrite.ExecutionContext;\n");
        out.write("import org.openrewrite.Preconditions;\n");
        out.write("import org.openrewrite.Recipe;\n");
        out.write("import org.openrewrite.TreeVisitor;\n");
        out.write("import org.openrewrite.java.JavaParser;\n");
        out.write("import org.openrewrite.java.JavaTemplate;\n");
        out.write("import org.openrewrite.java.JavaVisitor;\n");
        if (anyMethodMatcher) {
            out.write("import org.openrewrite.java.MethodMatcher;\n");
        }
        out.write("import org.openrewrite.java.search.*;\n");
        out.write("import org.openrewrite.java.template.Primitive;\n");
        out.write("import org.openrewrite.java.template.function.*;\n");
        out.write("import org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor;\n");
        out.write("import org.openrewrite.java.tree.*;\n");
        if (anySearchRecipe) {
            out.write("import org.openrewrite.marker.SearchResult;\n");
        }
        out.write("\n");

        out.write("import " + generatedAnnotation + ";\n");
        out.write("import java.util.*;\n");
        out.write("\n");
        out.write("import static org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor.EmbeddingOption.*;\n");

        out.write("\n");
    }

    private String newAbstractRefasterJavaVisitor(Map<String, TemplateDescriptor> beforeTemplates, RuleDescriptor descriptor, MethodMatcherConstants methodMatchers) {
        StringBuilder visitor = new StringBuilder();
        visitor.append("new AbstractRefasterJavaVisitor() {\n");

        // Create fields for the lazily initialized before/after templates used when matching
        for (Map.Entry<String, TemplateDescriptor> entry : beforeTemplates.entrySet()) {
            int arity = entry.getValue().getArity();
            for (int i = 0; i < arity; i++) {
                visitor.append("            JavaTemplate ")
                        .append(entry.getKey()).append(arity > 1 ? "$" + i : "")
                        .append(";\n");
            }
        }
        if (descriptor.afterTemplate != null && !descriptor.afterTemplate.method.body.stats.isEmpty()) {
            visitor.append("            JavaTemplate after;\n\n");
        }

        // Determine which visitMethods we should generate
        Map<String, Map<String, TemplateDescriptor>> templatesByLstType = new TreeMap<>();
        for (Map.Entry<String, TemplateDescriptor> entry : beforeTemplates.entrySet()) {
            for (String lstType : entry.getValue().getTypes()) {
                templatesByLstType.computeIfAbsent(lstType, k -> new TreeMap<>())
                        .put(entry.getKey(), entry.getValue());
            }
        }
        templatesByLstType.forEach((lstType, typeBeforeTemplates) ->
                visitor.append(generateVisitMethod(typeBeforeTemplates, descriptor, lstType, methodMatchers)));
        visitor.append("        }");
        return visitor.toString();
    }

    private String generateVisitMethod(Map<String, TemplateDescriptor> beforeTemplates, RuleDescriptor descriptor, String lstType, MethodMatcherConstants methodMatchers) {
        StringBuilder visitMethod = new StringBuilder();
        String methodSuffix = lstType.startsWith("J.") ? lstType.substring(2) : lstType;
        visitMethod.append("            @Override\n");
        visitMethod.append("            public J visit").append(methodSuffix).append("(").append(lstType).append(" elem, ExecutionContext ctx) {\n");
        if ("Statement".equals(lstType)) {
            visitMethod.append("                if (elem instanceof J.Block) {\n");
            visitMethod.append("                    // FIXME workaround\n");
            visitMethod.append("                    return elem;\n");
            visitMethod.append("                }\n");
        }

        visitMethod.append("                JavaTemplate.Matcher matcher;\n");
        visitMethod.append(generateTypeAssignabilityGuard(beforeTemplates, descriptor, methodSuffix));

        for (Map.Entry<String, TemplateDescriptor> entry : beforeTemplates.entrySet()) {
            visitMethod.append(generateTemplateMatchBlock(entry.getKey(), entry.getValue(), descriptor, lstType, methodMatchers));
        }
        visitMethod.append("                return super.visit").append(methodSuffix).append("(elem, ctx);\n");
        visitMethod.append("            }\n");
        visitMethod.append("\n");
        return visitMethod.toString();
    }

    private String generateTypeAssignabilityGuard(Map<String, TemplateDescriptor> beforeTemplates, RuleDescriptor descriptor, String methodSuffix) {
        if (descriptor.afterTemplate == null) {
            return "";
        }
        Types types = Types.instance(processingEnv.getContext());
        Type afterReturnType = descriptor.afterTemplate.method.getReturnType().type;
        if (afterReturnType instanceof Type.JCVoidType) {
            return "";
        }
        String hoistedGuardType = null;
        Type beforeGuardType = null;
        for (TemplateDescriptor bt : beforeTemplates.values()) {
            Type beforeReturnType = bt.method.getReturnType().type;
            if (!(beforeReturnType instanceof Type.JCVoidType) &&
                    !types.isSubtype(types.erasure(afterReturnType), types.erasure(beforeReturnType))) {
                hoistedGuardType = types.erasure(afterReturnType).tsym.getQualifiedName().toString();
                beforeGuardType = beforeReturnType;
                break;
            }
        }
        if (hoistedGuardType == null) {
            return "";
        }
        printWarningOnce(processingEnv,
                "@AfterTemplate return type '" + afterReturnType.tsym.getSimpleName() +
                        "' is not a subtype of @BeforeTemplate return type '" + beforeGuardType.tsym.getSimpleName() +
                        "'. A runtime guard will skip matches where the wider type is incompatible with the " +
                        "surrounding context. To always apply the recipe, have the @AfterTemplate return the same " +
                        "type as the @BeforeTemplate (or a subtype of it).",
                descriptor.afterTemplate.method.sym);
        return "                if (!isAssignableToTargetType(\"" + hoistedGuardType + "\")) {\n" +
                "                    return super.visit" + methodSuffix + "(elem, ctx);\n" +
                "                }\n";
    }

    private String generateTemplateMatchBlock(String templateName, TemplateDescriptor beforeTemplate, RuleDescriptor descriptor, String lstType, MethodMatcherConstants methodMatchers) {
        StringBuilder block = new StringBuilder();
        String methodSuffix = lstType.startsWith("J.") ? lstType.substring(2) : lstType;
        int arity = beforeTemplate.getArity();
        for (int i = 0; i < arity; i++) {
            if (!beforeTemplate.getTypes(i).contains(lstType)) {
                continue;
            }
            int variantStart = block.length();
            String variableName = templateName + (arity > 1 ? "$" + i : "");
            block
                    .append("                if (").append(variableName).append(" == null) {\n")
                    .append("                    ").append(variableName).append(" = ")
                    .append(indentNewLine(beforeTemplate.toJavaTemplateBuilder(i), 20))
                    .append(".build();\n")
                    .append("                }\n")
                    .append("                if ((matcher = ").append(variableName).append(".matcher(getCursor())).find()) {\n");

            Map<Name, Integer> beforeParameters = RefasterTemplateProcessor.findParameterOrder(beforeTemplate.method, i);
            for (JCTree.JCVariableDecl param : beforeTemplate.method.getParameters()) {
                com.sun.tools.javac.util.List<JCTree.JCAnnotation> annotations = param.getModifiers().getAnnotations();
                for (JCTree.JCAnnotation jcAnnotation : annotations) {
                    String annotationType = jcAnnotation.attribute.type.tsym.getQualifiedName().toString();
                    if (!beforeParameters.containsKey(param.name) && annotationType.startsWith("org.openrewrite.java.template")) {
                        printNoteOnce(processingEnv, "Ignoring annotation " + annotationType + " on unused parameter " + param.name, beforeTemplate.classDecl.sym);
                    } else if ("org.openrewrite.java.template.NotMatches".equals(annotationType)) {
                        String matcher = ((Type.ClassType) jcAnnotation.attribute.getValue().values.get(0).snd.getValue()).tsym.getQualifiedName().toString();
                        block.append("                    if (new ").append(matcher).append("().matches((Expression) matcher.parameter(").append(beforeParameters.get(param.name)).append("))) {\n");
                        block.append("                        return super.visit").append(methodSuffix).append("(elem, ctx);\n");
                        block.append("                    }\n");
                    } else if ("org.openrewrite.java.template.Matches".equals(annotationType)) {
                        String matcher = ((Type.ClassType) jcAnnotation.attribute.getValue().values.get(0).snd.getValue()).tsym.getQualifiedName().toString();
                        block.append("                    if (!new ").append(matcher).append("().matches((Expression) matcher.parameter(").append(beforeParameters.get(param.name)).append("))) {\n");
                        block.append("                        return super.visit").append(methodSuffix).append("(elem, ctx);\n");
                        block.append("                    }\n");
                    }
                }
            }
            block.append(generateReferenceComparisonGuard(beforeTemplate, i, beforeParameters, methodSuffix));

            if (descriptor.afterTemplate == null) {
                block.append("                    return SearchResult.found(elem);\n");
            } else {
                block.append(generateAfterApplication(descriptor.afterTemplate, beforeParameters, methodSuffix));
            }
            block.append("                }\n");
            String guard = "MethodInvocation".equals(methodSuffix) || "NewClass".equals(methodSuffix) ?
                    methodMatcherGuard(beforeTemplate, i, methodMatchers) :
                    "Binary".equals(methodSuffix) || "Unary".equals(methodSuffix) || "Ternary".equals(methodSuffix) ?
                            shapeGuard(beforeTemplate, i, methodMatchers) : null;
            if (guard != null) {
                String variant = block.substring(variantStart, block.length() - 1);
                block.setLength(variantStart);
                block.append("                if (").append(guard).append(") {\n")
                        .append(indent(variant, 4)).append("\n")
                        .append("                }\n");
            }
        }
        return block.toString();
    }

    // The template matcher applies the template to every candidate, so reject what it would reject before calling it
    private @Nullable String methodMatcherGuard(TemplateDescriptor template, int variant, MethodMatcherConstants methodMatchers) {
        JCTree invocation = rootInvocation(template, variant);
        Symbol.MethodSymbol method = invocation == null ? null : calledMethod(invocation);
        if (method == null) {
            return null;
        }
        com.sun.tools.javac.util.List<JCTree.JCExpression> args = TreeInfo.args(invocation);
        StringBuilder guard = new StringBuilder(methodMatchers.constantFor(method)).append(".matches(elem)");
        if ((method.flags() & Flags.VARARGS) == 0) {
            guard.append(" && hasArgumentCount(elem, ").append(args.size()).append(")");
        }
        for (int i = 0; i < args.size(); i++) {
            String literal = exactLiteral(TreeInfo.skipParens(args.get(i)));
            if (literal != null) {
                guard.append(" && hasLiteralArgument(elem, ").append(i).append(", ").append(literal).append(")");
            }
        }
        return guard.toString();
    }

    // Like methodMatcherGuard, but for operators: the matcher unwraps parentheses and compares operators and the
    // operands in order, so check the root's operator and what each operand must be before calling it
    private @Nullable String shapeGuard(TemplateDescriptor template, int variant, MethodMatcherConstants methodMatchers) {
        if (template.method.body.stats.size() != 1) {
            return null;
        }
        JCTree root = template.root(variant);
        if (root instanceof JCTree.JCExpression) {
            root = TreeInfo.skipParens((JCTree.JCExpression) root);
        }
        List<String> conditions = new ArrayList<>();
        if (root instanceof JCTree.JCBinary) {
            JCTree.JCBinary binary = (JCTree.JCBinary) root;
            conditions.add("elem.getOperator() == J.Binary.Type." + binaryOperator(binary.getTag()));
            addOperandCondition(conditions, "elem.getLeft()", binary.lhs, methodMatchers);
            addOperandCondition(conditions, "elem.getRight()", binary.rhs, methodMatchers);
        } else if (root instanceof JCTree.JCUnary) {
            JCTree.JCUnary unary = (JCTree.JCUnary) root;
            conditions.add("elem.getOperator() == J.Unary.Type." + unaryOperator(unary.getTag()));
            addOperandCondition(conditions, "elem.getExpression()", unary.arg, methodMatchers);
        } else if (root instanceof JCTree.JCConditional) {
            JCTree.JCConditional conditional = (JCTree.JCConditional) root;
            addOperandCondition(conditions, "elem.getCondition()", conditional.cond, methodMatchers);
            addOperandCondition(conditions, "elem.getTruePart()", conditional.truepart, methodMatchers);
            addOperandCondition(conditions, "elem.getFalsePart()", conditional.falsepart, methodMatchers);
        }
        return conditions.isEmpty() ? null : String.join(" && ", conditions);
    }

    private void addOperandCondition(List<String> conditions, String operand, JCTree.JCExpression templateOperand, MethodMatcherConstants methodMatchers) {
        JCTree.JCExpression expression = TreeInfo.skipParens(templateOperand);
        if (expression instanceof JCTree.JCBinary) {
            conditions.add("isBinary(" + operand + ", J.Binary.Type." + binaryOperator(expression.getTag()) + ")");
        } else if (expression instanceof JCTree.JCUnary) {
            conditions.add("isUnary(" + operand + ", J.Unary.Type." + unaryOperator(expression.getTag()) + ")");
        } else if (expression instanceof JCTree.JCMethodInvocation || expression instanceof JCTree.JCNewClass) {
            Symbol.MethodSymbol method = calledMethod(expression);
            if (method != null) {
                conditions.add("isCall(" + operand + ", " + methodMatchers.constantFor(method) +
                        ((method.flags() & Flags.VARARGS) == 0 ? ", " + TreeInfo.args(expression).size() : "") + ")");
            }
        } else {
            String literal = exactLiteral(expression);
            if (literal != null) {
                conditions.add("isLiteral(" + operand + ", " + literal + ")");
            }
        }
    }

    private static Symbol.@Nullable MethodSymbol calledMethod(JCTree invocation) {
        Symbol method = invocation instanceof JCTree.JCMethodInvocation ?
                TreeInfo.symbol(((JCTree.JCMethodInvocation) invocation).meth) :
                invocation instanceof JCTree.JCNewClass ? ((JCTree.JCNewClass) invocation).constructor : null;
        return method instanceof Symbol.MethodSymbol &&
               !method.owner.getQualifiedName().toString().startsWith("com.google.errorprone.refaster.") ?
                (Symbol.MethodSymbol) method : null;
    }

    private static String binaryOperator(JCTree.Tag tag) {
        switch (tag) {
            case PLUS:
                return "Addition";
            case MINUS:
                return "Subtraction";
            case MUL:
                return "Multiplication";
            case DIV:
                return "Division";
            case MOD:
                return "Modulo";
            case LT:
                return "LessThan";
            case GT:
                return "GreaterThan";
            case LE:
                return "LessThanOrEqual";
            case GE:
                return "GreaterThanOrEqual";
            case EQ:
                return "Equal";
            case NE:
                return "NotEqual";
            case BITAND:
                return "BitAnd";
            case BITOR:
                return "BitOr";
            case BITXOR:
                return "BitXor";
            case SL:
                return "LeftShift";
            case SR:
                return "RightShift";
            case USR:
                return "UnsignedRightShift";
            case OR:
                return "Or";
            case AND:
                return "And";
            default:
                throw new IllegalArgumentException("Unexpected binary operator " + tag);
        }
    }

    private static String unaryOperator(JCTree.Tag tag) {
        switch (tag) {
            case PREINC:
                return "PreIncrement";
            case PREDEC:
                return "PreDecrement";
            case POSTINC:
                return "PostIncrement";
            case POSTDEC:
                return "PostDecrement";
            case POS:
                return "Positive";
            case NEG:
                return "Negative";
            case COMPL:
                return "Complement";
            case NOT:
                return "Not";
            default:
                throw new IllegalArgumentException("Unexpected unary operator " + tag);
        }
    }

    // Numeric literals are left to the matcher, which also accepts a literal of another type with the same value
    private @Nullable String exactLiteral(JCTree.JCExpression expression) {
        if (!(expression instanceof JCTree.JCLiteral)) {
            return null;
        }
        JCTree.JCLiteral literal = (JCTree.JCLiteral) expression;
        switch (literal.typetag) {
            case BOOLEAN:
            case CHAR:
            case CLASS:
                return processingEnv.getElementUtils().getConstantExpression(literal.getValue());
            case BOT:
                return "null";
            default:
                return null;
        }
    }

    private static @Nullable JCTree rootInvocation(TemplateDescriptor template, int variant) {
        if (template.method.body.stats.size() != 1) {
            return null;
        }
        JCTree root = template.root(variant);
        if (root instanceof JCTree.JCExpression) {
            root = TreeInfo.skipParens((JCTree.JCExpression) root);
        }
        return root instanceof JCTree.JCMethodInvocation || root instanceof JCTree.JCNewClass ? root : null;
    }

    private static String generateReferenceComparisonGuard(TemplateDescriptor beforeTemplate, int arity, Map<Name, Integer> beforeParameters, String methodSuffix) {
        Set<Integer> operandIndexes = new TreeSet<>();
        new TreeScanner() {
            @Override
            public void scan(JCTree tree) {
                if (tree instanceof JCTree.JCMethodInvocation && isAnyOfCall((JCTree.JCMethodInvocation) tree)) {
                    super.scan(((JCTree.JCMethodInvocation) tree).getArguments().get(arity));
                    return;
                }
                if (tree instanceof JCTree.JCBinary && (tree.hasTag(JCTree.Tag.EQ) || tree.hasTag(JCTree.Tag.NE))) {
                    JCTree.JCBinary binary = (JCTree.JCBinary) tree;
                    addTypeVariableParameter(binary.lhs);
                    addTypeVariableParameter(binary.rhs);
                }
                super.scan(tree);
            }

            private void addTypeVariableParameter(JCTree.JCExpression operand) {
                JCTree.JCExpression expression = TreeInfo.skipParens(operand);
                if (expression instanceof JCTree.JCIdent && ((JCTree.JCIdent) expression).sym.type instanceof Type.TypeVar) {
                    Symbol sym = ((JCTree.JCIdent) expression).sym;
                    if (beforeTemplate.method.getParameters().stream().anyMatch(p -> p.sym == sym)) {
                        operandIndexes.add(beforeParameters.get(sym.name));
                    }
                }
            }
        }.scan(beforeTemplate.method.body);
        if (operandIndexes.isEmpty()) {
            return "";
        }
        return "                    if (anyPrimitive(" +
                operandIndexes.stream().map(i -> "matcher.parameter(" + i + ")").collect(joining(", ")) +
                ")) {\n" +
                "                        return super.visit" + methodSuffix + "(elem, ctx);\n" +
                "                    }\n";
    }

    private @NonNull CharSequence generateAfterApplication(TemplateDescriptor afterTemplate, Map<Name, Integer> beforeParameters, String methodSuffix) {
        StringBuilder result = new StringBuilder();
        List<String> embedOptions = new ArrayList<>();
        JCTree.JCExpression afterReturn = getReturnExpression(afterTemplate.method);
        if (afterReturn instanceof JCTree.JCParens ||
                afterReturn instanceof JCTree.JCUnary && ((JCTree.JCUnary) afterReturn).getExpression() instanceof JCTree.JCParens) {
            embedOptions.add("REMOVE_PARENS");
        }
        // TODO check if after template contains type or member references
        embedOptions.add("SHORTEN_NAMES");
        if (simplifyBooleans(afterTemplate.method)) {
            embedOptions.add("SIMPLIFY_BOOLEANS");
        }
        if (!getMethodTreeAnnotations(afterTemplate.method, USE_IMPORT_POLICY::equals).isEmpty()) {
            // Assume ImportPolicy.STATIC_IMPORT_ALWAYS, as that's all we see in error-prone-support
            embedOptions.add("STATIC_IMPORT_ALWAYS");
        }
        if (afterTemplate.method.body.stats.isEmpty()) {
            result.append("                    maybeRemoveImportsNoLongerReferenced(elem, null);\n");
            result.append("                    return null;\n");
            return result;
        }
        if (("MethodInvocation".equals(methodSuffix) || "NewClass".equals(methodSuffix)) && !canBeStatement(afterReturn)) {
            result.append("                    if (isStatementRequired()) {\n");
            result.append("                        return super.visit").append(methodSuffix).append("(elem, ctx);\n");
            result.append("                    }\n");
        }

        result
                .append("                    if (after == null) {\n")
                .append("                        after = ")
                .append(indentNewLine(afterTemplate.toJavaTemplateBuilder(0), 24))
                .append(".build();\n")
                .append("                    }\n")
                .append("                    return embed(\n")
                .append("                            after.apply(getCursor(), elem.getCoordinates().replace()");
        Map<Name, Integer> afterParameters = RefasterTemplateProcessor.findParameterOrder(afterTemplate.method, 0);
        String parameters = matchParameters(beforeParameters, afterParameters);
        if (!parameters.isEmpty()) {
            result.append(", ").append(parameters);
        }
        result.append("),\n");
        result.append("                            getCursor(),\n");
        result.append("                            ctx,\n");
        result.append("                            ").append(String.join(", ", embedOptions)).append("\n");
        result.append("                    );\n");
        return result;
    }

    private static boolean canBeStatement(JCTree.@Nullable JCExpression expression) {
        // Not an expression at all, such as a throw statement
        return expression == null || TreeInfo.isExpressionStatement(TreeInfo.skipParens(expression));
    }

    private static boolean simplifyBooleans(JCTree.JCMethodDecl template) {
        if (template.getReturnType().type.getTag() == TypeTag.BOOLEAN) {
            return true;
        }
        return new TreeScanner() {
            boolean found;

            boolean find(JCTree tree) {
                scan(tree);
                return found;
            }

            @Override
            public void visitBinary(JCTree.JCBinary jcBinary) {
                found |= jcBinary.type.getTag() == TypeTag.BOOLEAN;
                super.visitBinary(jcBinary);
            }

            @Override
            public void visitConditional(JCTree.JCConditional jcConditional) {
                found = true;
            }

            @Override
            public void visitUnary(JCTree.JCUnary jcUnary) {
                found |= jcUnary.type.getTag() == TypeTag.BOOLEAN;
                super.visitUnary(jcUnary);
            }
        }.find(template.getBody());
    }

    private static class DescriptorInfo {
        String displayName;
        StringBuilder description;
        final Set<String> tags = new LinkedHashSet<>();

        DescriptorInfo(String displayName, String description) {
            this.displayName = displayName;
            this.description = new StringBuilder(description);
        }
    }

    private String recipeDescriptor(JCTree.JCClassDecl classDecl, RuleDescriptor descriptor, String defaultDisplayName, String defaultDescription) {
        DescriptorInfo info = new DescriptorInfo(defaultDisplayName, defaultDescription);
        parseJavadocDescriptor(classDecl, info);
        applyAnnotationOverrides(classDecl, descriptor, info);
        return renderDescriptorMethods(info);
    }

    private void parseJavadocDescriptor(JCTree.JCClassDecl classDecl, DescriptorInfo info) {
        Tokens.Comment comment = cu.docComments.getComment(classDecl);
        if (comment != null && comment.getText() != null && !comment.getText().isEmpty()) {
            String commentText = comment.getText()
                    .replace("<p>", "")
                    .replace("<pre>{@code", "```java")
                    .replace("}</pre>", "```\n")
                    .replaceAll("(?s)\\{@\\S+\\s+(.*?)}", "`$1`")
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\b", "\\b")
                    .replace("\t", "\\t")
                    .replace("\f", "\\f")
                    .replace("\r", "\\r");
            String[] lines = commentText.split("\\.\\R+", 2);
            if (lines.length == 1 || lines[1].trim().isEmpty()) {
                String firstLine = lines[0].trim().replace("\n", "");
                info.description = firstLine.endsWith(".") ? new StringBuilder(firstLine) : new StringBuilder(firstLine).append('.');
            } else {
                String firstLine = lines[0].trim().replace("\n", "");
                info.displayName = firstLine.endsWith(".") ? firstLine.substring(0, firstLine.length() - 1) : firstLine;
                info.description = new StringBuilder(lines[1].trim().replace("\n", "\\n"));
                if (!info.description.toString().endsWith(".")) {
                    if (info.description.toString().endsWith("```")) {
                        info.description.append("\\n");
                    }
                    info.description.append('.');
                }
            }
        }
    }

    private void applyAnnotationOverrides(JCTree.JCClassDecl classDecl, RuleDescriptor descriptor, DescriptorInfo info) {
        for (JCTree.JCAnnotation annotation : classDecl.getModifiers().getAnnotations()) {
            String annotationFqn = annotation.type.toString();
            if ("org.openrewrite.java.template.RecipeDescriptor".equals(annotationFqn)) {
                for (JCTree.JCExpression argExpr : annotation.getArguments()) {
                    JCTree.JCAssign arg = (JCTree.JCAssign) argExpr;
                    switch (arg.lhs.toString()) {
                        case "name":
                            info.displayName = escapeJava(((JCTree.JCLiteral) arg.rhs).getValue().toString());
                            break;
                        case "description":
                            info.description = new StringBuilder(escapeJava(((JCTree.JCLiteral) arg.rhs).getValue().toString()));
                            break;
                        case "tags":
                            if (arg.rhs instanceof JCTree.JCLiteral) {
                                info.tags.add(escapeJava(((JCTree.JCLiteral) arg.rhs).getValue().toString()));
                            } else if (arg.rhs instanceof JCTree.JCNewArray) {
                                for (JCTree.JCExpression e : ((JCTree.JCNewArray) arg.rhs).elems) {
                                    info.tags.add(escapeJava(((JCTree.JCLiteral) e).getValue().toString()));
                                }
                            }
                            break;
                    }
                }
                break;
            } else if ("tech.picnic.errorprone.refaster.annotation.OnlineDocumentation".equals(annotationFqn)) {
                if (annotation.getArguments().isEmpty()) {
                    info.description.append("\\n[Source](https://error-prone.picnic.tech/refasterrules/").append(classDecl.name.toString()).append(").");
                }
            } else if ("java.lang.SuppressWarnings".equals(annotationFqn)) {
                addRspecTags(annotation, info.tags);
            }
        }

        if (descriptor != null) {
            for (TemplateDescriptor beforeTemplate : descriptor.beforeTemplates) {
                for (JCTree.JCAnnotation annotation : beforeTemplate.method.getModifiers().getAnnotations()) {
                    if ("SuppressWarnings".equals(((JCTree.JCIdent) annotation.annotationType).getName().toString())) {
                        addRspecTags(annotation, info.tags);
                    }
                }
            }
        }
    }

    private static String renderDescriptorMethods(DescriptorInfo info) {
        String recipeDescriptor = "    @Override\n" +
                "    public String getDisplayName() {\n" +
                "        //language=markdown\n" +
                "        return \"" + info.displayName + "\";\n" +
                "    }\n" +
                "\n" +
                "    @Override\n" +
                "    public String getDescription() {\n" +
                "        //language=markdown\n" +
                "        return \"" + info.description + "\";\n" +
                "    }\n" +
                "\n";

        if (info.tags.size() == 1) {
            recipeDescriptor += "    @Override\n" +
                    "    public Set<String> getTags() {\n" +
                    "        return Collections.singleton(\"" + String.join("\", \"", info.tags) + "\");\n" +
                    "    }\n" +
                    "\n";
        } else if (info.tags.size() > 1) {
            recipeDescriptor += "    @Override\n" +
                    "    public Set<String> getTags() {\n" +
                    "        return new HashSet<>(Arrays.asList(\"" + String.join("\", \"", info.tags) + "\"));\n" +
                    "    }\n" +
                    "\n";
        }

        return recipeDescriptor;
    }

    private static void addRspecTags(JCTree.JCAnnotation annotation, Set<String> tags) {
        for (JCTree.JCExpression argExpr : annotation.getArguments()) {
            if (argExpr instanceof JCTree.JCAssign) {
                Consumer<JCTree.JCExpression> addTag = expr -> {
                    if (expr instanceof JCTree.JCLiteral) {
                        String value = ((JCTree.JCLiteral) expr).getValue().toString();
                        if (value.startsWith("java:")) {
                            tags.add("RSPEC-" + value.substring("java:".length()));
                        }
                    }
                };
                JCTree.JCExpression rhs = ((JCTree.JCAssign) argExpr).rhs;
                if (rhs instanceof JCTree.JCNewArray) {
                    ((JCTree.JCNewArray) rhs).elems.forEach(addTag);
                } else {
                    addTag.accept(rhs);
                }
            }
        }
    }

    /* Generate the minimal precondition that would allow to match each before template individually. */
    private static @Nullable Precondition generatePreconditions(List<TemplateDescriptor> beforeTemplates, MethodMatcherConstants methodMatchers) {
        Set<Set<Precondition>> preconditions = new HashSet<>();
        for (TemplateDescriptor beforeTemplate : beforeTemplates) {
            int arity = beforeTemplate.getArity();
            for (int i = 0; i < arity; i++) {
                Set<Precondition> usesVisitors = new LinkedHashSet<>();

                for (Symbol.ClassSymbol usedType : beforeTemplate.usedTypes(i)) {
                    String name = usedType.getQualifiedName().toString().replace('$', '.');
                    if (!name.startsWith("java.lang.") && !name.startsWith("com.google.errorprone.refaster.")) {
                        usesVisitors.add(new Precondition.Rule("new UsesType<>(\"" + name + "\", true)"));
                    }
                }
                for (Symbol.MethodSymbol method : beforeTemplate.usedMethods(i)) {
                    if (method.owner.getQualifiedName().toString().startsWith("com.google.errorprone.refaster.")) {
                        continue;
                    }
                    usesVisitors.add(new Precondition.Rule("new UsesMethod<>(" + methodMatchers.constantFor(method) + ")"));
                }

                if (!usesVisitors.isEmpty()) {
                    preconditions.add(usesVisitors);
                } else {
                    return null; // At least one of the before templates has no preconditions, so we can not use any preconditions
                }
            }
        }

        if (preconditions.isEmpty()) {
            return null;
        }

        return new Precondition.Or(
                preconditions.stream()
                        .map(Precondition.And::new)
                        .collect(toSet())
        ).prune();
    }
}
