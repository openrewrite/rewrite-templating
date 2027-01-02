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
 * OpenRewrite recipes created for Refaster template {@code refaster.MethodInvocationGuards}.
 */
@SuppressWarnings("all")
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class MethodInvocationGuardsRecipes extends Recipe {
    /**
     * Instantiates a new instance.
     */
    public MethodInvocationGuardsRecipes() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "`MethodInvocationGuards` Refaster recipes";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Refaster template recipes for `refaster.MethodInvocationGuards`.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        return Arrays.asList(
                new StringIsEmptyRecipe(),
                new EqualsNullRecipe(),
                new IndexOfCharRecipe(),
                new SplitOnPipeRecipe(),
                new FormatSingleStringRecipe(),
                new EmptyStringBuilderRecipe()
        );
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code MethodInvocationGuards.StringIsEmpty}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class StringIsEmptyRecipe extends Recipe {

        private static final MethodMatcher STRING_EQUALS = new MethodMatcher("java.lang.String equals(..)", true);

        /**
         * Instantiates a new instance.
         */
        public StringIsEmptyRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `MethodInvocationGuards.StringIsEmpty`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class StringIsEmpty {\n    \n    @BeforeTemplate\n    boolean before(String s) {\n        return Refaster.anyOf(s.equals(\"\"), \"\".equals(s));\n    }\n    \n    @AfterTemplate\n    boolean after(String s) {\n        return s.isEmpty();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before$0;
                JavaTemplate before$1;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (STRING_EQUALS.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, "")) {
                        if (before$0 == null) {
                            before$0 = JavaTemplate.builder("#{s:any(java.lang.String)}.equals(\"\")").build();
                        }
                        if ((matcher = before$0.matcher(getCursor())).find()) {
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
                    if (STRING_EQUALS.matches(elem) && hasArgumentCount(elem, 1)) {
                        if (before$1 == null) {
                            before$1 = JavaTemplate.builder("\"\".equals(#{s:any(java.lang.String)})").build();
                        }
                        if ((matcher = before$1.matcher(getCursor())).find()) {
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
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(STRING_EQUALS),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code MethodInvocationGuards.EqualsNull}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class EqualsNullRecipe extends Recipe {

        private static final MethodMatcher OBJECTS_EQUALS = new MethodMatcher("java.util.Objects equals(..)", true);

        /**
         * Instantiates a new instance.
         */
        public EqualsNullRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `MethodInvocationGuards.EqualsNull`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class EqualsNull {\n    \n    @BeforeTemplate\n    boolean before(Object o) {\n        return Objects.equals(o, null);\n    }\n    \n    @AfterTemplate\n    boolean after(Object o) {\n        return o == null;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (OBJECTS_EQUALS.matches(elem) && hasArgumentCount(elem, 2) && hasLiteralArgument(elem, 1, null)) {
                        if (before == null) {
                            before = JavaTemplate.builder("java.util.Objects.equals(#{o:any(java.lang.Object)}, null)").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (isStatementRequired()) {
                                return super.visitMethodInvocation(elem, ctx);
                            }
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
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.util.Objects", true),
                            new UsesMethod<>(OBJECTS_EQUALS),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code MethodInvocationGuards.IndexOfChar}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class IndexOfCharRecipe extends Recipe {

        private static final MethodMatcher STRING_INDEX_OF = new MethodMatcher("java.lang.String indexOf(..)", true);

        /**
         * Instantiates a new instance.
         */
        public IndexOfCharRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `MethodInvocationGuards.IndexOfChar`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class IndexOfChar {\n    \n    @BeforeTemplate\n    int before(String s) {\n        return s.indexOf('\"');\n    }\n    \n    @AfterTemplate\n    int after(String s) {\n        return s.indexOf(\"\\\"\");\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (STRING_INDEX_OF.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, '"')) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{s:any(java.lang.String)}.indexOf('\"')").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{s:any(java.lang.String)}.indexOf(\"\\\"\")").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(STRING_INDEX_OF),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code MethodInvocationGuards.SplitOnPipe}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class SplitOnPipeRecipe extends Recipe {

        private static final MethodMatcher STRING_SPLIT = new MethodMatcher("java.lang.String split(..)", true);

        /**
         * Instantiates a new instance.
         */
        public SplitOnPipeRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `MethodInvocationGuards.SplitOnPipe`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class SplitOnPipe {\n    \n    @BeforeTemplate\n    String[] before(String s) {\n        return s.split(\"\\\\|\");\n    }\n    \n    @AfterTemplate\n    String[] after(String s) {\n        return s.split(Pattern.quote(\"|\"));\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (STRING_SPLIT.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, "\\|")) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{s:any(java.lang.String)}.split(\"\\\\|\")")
                                    .bindType("java.lang.String[]").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{s:any(java.lang.String)}.split(java.util.regex.Pattern.quote(\"|\"))")
                                        .bindType("java.lang.String[]").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(STRING_SPLIT),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code MethodInvocationGuards.FormatSingleString}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class FormatSingleStringRecipe extends Recipe {

        private static final MethodMatcher STRING_FORMAT = new MethodMatcher("java.lang.String format(..)", true);

        /**
         * Instantiates a new instance.
         */
        public FormatSingleStringRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `MethodInvocationGuards.FormatSingleString`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class FormatSingleString {\n    \n    @BeforeTemplate\n    String before(Object o) {\n        return String.format(\"%s\", o);\n    }\n    \n    @AfterTemplate\n    String after(Object o) {\n        return String.valueOf(o);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (STRING_FORMAT.matches(elem) && hasLiteralArgument(elem, 0, "%s")) {
                        if (before == null) {
                            before = JavaTemplate.builder("String.format(\"%s\", #{o:any(java.lang.Object)})")
                                    .bindType("java.lang.String").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("String.valueOf(#{o:any(java.lang.Object)})")
                                        .bindType("java.lang.String").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(STRING_FORMAT),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code MethodInvocationGuards.EmptyStringBuilder}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class EmptyStringBuilderRecipe extends Recipe {

        private static final MethodMatcher NEW_STRING_BUILDER = new MethodMatcher("java.lang.StringBuilder <init>(..)", true);

        /**
         * Instantiates a new instance.
         */
        public EmptyStringBuilderRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `MethodInvocationGuards.EmptyStringBuilder`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class EmptyStringBuilder {\n    \n    @BeforeTemplate\n    StringBuilder before() {\n        return new StringBuilder(\"\");\n    }\n    \n    @AfterTemplate\n    StringBuilder after() {\n        return new StringBuilder();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitNewClass(J.NewClass elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (NEW_STRING_BUILDER.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, "")) {
                        if (before == null) {
                            before = JavaTemplate.builder("new StringBuilder(\"\")")
                                    .bindType("java.lang.StringBuilder").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("new StringBuilder()")
                                        .bindType("java.lang.StringBuilder").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace()),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    return super.visitNewClass(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(NEW_STRING_BUILDER),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

}
