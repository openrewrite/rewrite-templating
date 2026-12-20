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
import org.openrewrite.java.search.*;
import org.openrewrite.java.template.Primitive;
import org.openrewrite.java.template.function.*;
import org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor;
import org.openrewrite.java.tree.*;

import javax.annotation.Generated;
import java.util.*;

import static org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor.EmbeddingOption.*;

/**
 * OpenRewrite recipes created for Refaster template {@code refaster.Parameters}.
 */
@SuppressWarnings("all")
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class ParametersRecipes extends Recipe {
    /**
     * Instantiates a new instance.
     */
    public ParametersRecipes() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "`Parameters` Refaster recipes";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Refaster template recipes for `refaster.Parameters`.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        return Arrays.asList(
                new AnnotatedRecipe(),
                new AnnotatedArrayRecipe(),
                new ReuseRecipe(),
                new OrderRecipe()
        );
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Parameters.Annotated}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class AnnotatedRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public AnnotatedRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Parameters.Annotated";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Parameters with annotations.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.Equal) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{s:any(java.lang.String)} == #{s}").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{s:any(java.lang.String)}.equals(#{s})").build();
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
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Parameters.AnnotatedArray}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class AnnotatedArrayRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public AnnotatedArrayRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Parameters.AnnotatedArray";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Parameters with annotations.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.Equal) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{s:any(java.lang.String[])} == #{s}").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{s:any(java.lang.String[])}.equals(#{s})").build();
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
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Parameters.Reuse}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class ReuseRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public ReuseRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Parameters.Reuse`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic class Reuse {\n    \n    @BeforeTemplate\n    boolean before(String s) {\n        return s == s;\n    }\n    \n    @AfterTemplate\n    boolean after(String s) {\n        return s.equals(s);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.Equal) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{s:any(java.lang.String)} == #{s}").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{s:any(java.lang.String)}.equals(#{s})").build();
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
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Parameters.Order}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class OrderRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public OrderRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Parameters.Order`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic class Order {\n    \n    @BeforeTemplate\n    boolean before1(int a, int b) {\n        return a == b;\n    }\n    \n    @BeforeTemplate\n    boolean before2(int a, int b) {\n        return b == a;\n    }\n    \n    @AfterTemplate\n    boolean after(int a, int b) {\n        return a == b;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before1;
                JavaTemplate before2;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.Equal) {
                        if (before1 == null) {
                            before1 = JavaTemplate.builder("#{a:any(int)} == #{b:any(int)}").build();
                        }
                        if ((matcher = before1.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{a:any(int)} == #{b:any(int)}").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                            );
                        }
                    }
                    if (elem.getOperator() == J.Binary.Type.Equal) {
                        if (before2 == null) {
                            before2 = JavaTemplate.builder("#{b:any(int)} == #{a:any(int)}").build();
                        }
                        if ((matcher = before2.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{a:any(int)} == #{b:any(int)}").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(1), matcher.parameter(0)),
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
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

}
