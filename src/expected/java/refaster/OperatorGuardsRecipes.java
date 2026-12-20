/*
 * Copyright 2026 the original author or authors.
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
package refaster;

import org.jspecify.annotations.NullMarked;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Preconditions;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaParser;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.search.*;
import org.openrewrite.java.template.Primitive;
import org.openrewrite.java.template.function.*;
import org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor;
import org.openrewrite.java.tree.*;

import javax.annotation.Generated;
import java.util.*;

import static org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor.EmbeddingOption.*;

/**
 * OpenRewrite recipes created for Refaster template {@code refaster.OperatorGuards}.
 */
@SuppressWarnings("all")
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class OperatorGuardsRecipes extends Recipe {
    /**
     * Instantiates a new instance.
     */
    public OperatorGuardsRecipes() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "`OperatorGuards` Refaster recipes";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Refaster template recipes for `refaster.OperatorGuards`.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        return Arrays.asList(
                new IsNullComparedToTrueRecipe(),
                new LengthIsZeroRecipe(),
                new NotLessThanRecipe(),
                new DoubleNegationRecipe(),
                new NegationInTernaryRecipe()
        );
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code OperatorGuards.IsNullComparedToTrue}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class IsNullComparedToTrueRecipe extends Recipe {

        private static final MethodMatcher OBJECTS_IS_NULL = new MethodMatcher("java.util.Objects isNull(..)", true);

        /**
         * Instantiates a new instance.
         */
        public IsNullComparedToTrueRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `OperatorGuards.IsNullComparedToTrue`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class IsNullComparedToTrue {\n    \n    @BeforeTemplate\n    boolean before(Object o) {\n        return Objects.isNull(o) == true;\n    }\n    \n    @AfterTemplate\n    boolean after(Object o) {\n        return o == null;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.Equal && isCall(elem.getLeft(), OBJECTS_IS_NULL, 1) && isLiteral(elem.getRight(), true)) {
                        if (before == null) {
                            before = JavaTemplate.builder("java.util.Objects.isNull(#{o:any(java.lang.Object)}) == true").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{o:any(java.lang.Object)} == null").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                            );
                        }
                    }
                    return super.visitBinary(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.util.Objects", true),
                            new UsesMethod<>(OBJECTS_IS_NULL),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code OperatorGuards.LengthIsZero}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class LengthIsZeroRecipe extends Recipe {

        private static final MethodMatcher STRING_LENGTH = new MethodMatcher("java.lang.String length(..)", true);

        /**
         * Instantiates a new instance.
         */
        public LengthIsZeroRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `OperatorGuards.LengthIsZero`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class LengthIsZero {\n    \n    @BeforeTemplate\n    boolean before(String s) {\n        return s.length() == 0;\n    }\n    \n    @AfterTemplate\n    boolean after(String s) {\n        return s.isEmpty();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.Equal && isCall(elem.getLeft(), STRING_LENGTH, 0)) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{s:any(java.lang.String)}.length() == 0").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{s:any(java.lang.String)}.isEmpty()").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                            );
                        }
                    }
                    return super.visitBinary(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(STRING_LENGTH),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code OperatorGuards.NotLessThan}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class NotLessThanRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public NotLessThanRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `OperatorGuards.NotLessThan`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class NotLessThan {\n    \n    @BeforeTemplate\n    boolean before(int a, int b) {\n        return !(a < b);\n    }\n    \n    @AfterTemplate\n    boolean after(int a, int b) {\n        return a >= b;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitUnary(J.Unary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Unary.Type.Not && isBinary(elem.getExpression(), J.Binary.Type.LessThan)) {
                        if (before == null) {
                            before = JavaTemplate.builder("!(#{a:any(int)} < #{b:any(int)})").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{a:any(int)} >= #{b:any(int)}").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                            );
                        }
                    }
                    return super.visitUnary(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code OperatorGuards.DoubleNegation}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class DoubleNegationRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public DoubleNegationRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `OperatorGuards.DoubleNegation`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class DoubleNegation {\n    \n    @BeforeTemplate\n    boolean before(boolean b) {\n        return !!b;\n    }\n    \n    @AfterTemplate\n    boolean after(boolean b) {\n        return b;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitUnary(J.Unary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Unary.Type.Not && isUnary(elem.getExpression(), J.Unary.Type.Not)) {
                        if (before == null) {
                            before = JavaTemplate.builder("!!#{b:any(boolean)}").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{b:any(boolean)}").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                            );
                        }
                    }
                    return super.visitUnary(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code OperatorGuards.NegationInTernary}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class NegationInTernaryRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public NegationInTernaryRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `OperatorGuards.NegationInTernary`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class NegationInTernary {\n    \n    @BeforeTemplate\n    boolean before(boolean a, boolean b) {\n        return a ? !b : b;\n    }\n    \n    @AfterTemplate\n    boolean after(boolean a, boolean b) {\n        return a != b;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitTernary(J.Ternary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (isUnary(elem.getTruePart(), J.Unary.Type.Not)) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{a:any(boolean)} ? !#{b:any(boolean)} : #{b}").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{a:any(boolean)} != #{b:any(boolean)}").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                            );
                        }
                    }
                    return super.visitTernary(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

}
