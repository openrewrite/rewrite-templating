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
 * OpenRewrite recipes created for Refaster template {@code refaster.ExpressionRoots}.
 */
@SuppressWarnings("all")
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class ExpressionRootsRecipes extends Recipe {
    /**
     * Instantiates a new instance.
     */
    public ExpressionRootsRecipes() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "`ExpressionRoots` Refaster recipes";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Refaster template recipes for `refaster.ExpressionRoots`.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        return Arrays.asList(
                new ObjectsToStringReferenceRecipe(),
                new ToArrayElementRecipe(),
                new RedundantIntCastRecipe(),
                new InstanceOfStringRecipe(),
                new EmptyStringArrayRecipe()
        );
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ExpressionRoots.ObjectsToStringReference}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class ObjectsToStringReferenceRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public ObjectsToStringReferenceRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ExpressionRoots.ObjectsToStringReference`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class ObjectsToStringReference {\n    \n    @BeforeTemplate\n    Function<Object, String> before() {\n        return Objects::toString;\n    }\n    \n    @AfterTemplate\n    Function<Object, String> after() {\n        return String::valueOf;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMemberReference(J.MemberReference elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (before == null) {
                        before = JavaTemplate.builder("java.util.Objects::toString")
                                .bindType("java.util.function.Function<java.lang.Object, java.lang.String>").build();
                    }
                    if ((matcher = before.matcher(getCursor())).find()) {
                        if (after == null) {
                            after = JavaTemplate.builder("String::valueOf")
                                    .bindType("java.util.function.Function<java.lang.Object, java.lang.String>").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace()),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES
                        );
                    }
                    return super.visitMemberReference(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.util.Objects", true),
                            new UsesType<>("java.util.function.Function", true),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ExpressionRoots.ToArrayElement}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class ToArrayElementRecipe extends Recipe {

        private static final MethodMatcher LIST_TO_ARRAY = new MethodMatcher("java.util.List toArray(..)", true);

        /**
         * Instantiates a new instance.
         */
        public ToArrayElementRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ExpressionRoots.ToArrayElement`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class ToArrayElement {\n    \n    @BeforeTemplate\n    Object before(List<?> list, int i) {\n        return list.toArray()[i];\n    }\n    \n    @AfterTemplate\n    Object after(List<?> list, int i) {\n        return list.get(i);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitArrayAccess(J.ArrayAccess elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (before == null) {
                        before = JavaTemplate.builder("#{list:any(java.util.List<?>)}.toArray()[#{i:any(int)}]")
                                .bindType("java.lang.Object").build();
                    }
                    if ((matcher = before.matcher(getCursor())).find()) {
                        if (after == null) {
                            after = JavaTemplate.builder("#{list:any(java.util.List<?>)}.get(#{i:any(int)})")
                                    .bindType("java.lang.Object").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1)),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES
                        );
                    }
                    return super.visitArrayAccess(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.util.List", true),
                            new UsesMethod<>(LIST_TO_ARRAY),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ExpressionRoots.RedundantIntCast}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class RedundantIntCastRecipe extends Recipe {

        private static final MethodMatcher MATH_ABS = new MethodMatcher("java.lang.Math abs(..)", true);

        /**
         * Instantiates a new instance.
         */
        public RedundantIntCastRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ExpressionRoots.RedundantIntCast`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class RedundantIntCast {\n    \n    @BeforeTemplate\n    int before(int i) {\n        return (int)Math.abs(i);\n    }\n    \n    @AfterTemplate\n    int after(int i) {\n        return Math.abs(i);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitTypeCast(J.TypeCast elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (before == null) {
                        before = JavaTemplate.builder("(int)Math.abs(#{i:any(int)})").build();
                    }
                    if ((matcher = before.matcher(getCursor())).find()) {
                        if (after == null) {
                            after = JavaTemplate.builder("Math.abs(#{i:any(int)})").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES
                        );
                    }
                    return super.visitTypeCast(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(MATH_ABS),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ExpressionRoots.InstanceOfString}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class InstanceOfStringRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public InstanceOfStringRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ExpressionRoots.InstanceOfString`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class InstanceOfString {\n    \n    @BeforeTemplate\n    boolean before(Object o) {\n        return o instanceof String;\n    }\n    \n    @AfterTemplate\n    boolean after(Object o) {\n        return String.class.isInstance(o);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitInstanceOf(J.InstanceOf elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (before == null) {
                        before = JavaTemplate.builder("#{o:any(java.lang.Object)} instanceof String").build();
                    }
                    if ((matcher = before.matcher(getCursor())).find()) {
                        if (after == null) {
                            after = JavaTemplate.builder("String.class.isInstance(#{o:any(java.lang.Object)})").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                        );
                    }
                    return super.visitInstanceOf(elem, ctx);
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
     * OpenRewrite recipe created for Refaster template {@code ExpressionRoots.EmptyStringArray}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class EmptyStringArrayRecipe extends Recipe {

        /**
         * Instantiates a new instance.
         */
        public EmptyStringArrayRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ExpressionRoots.EmptyStringArray`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class EmptyStringArray {\n    \n    @BeforeTemplate\n    String[] before() {\n        return new String[]{};\n    }\n    \n    @AfterTemplate\n    String[] after() {\n        return new String[0];\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitNewArray(J.NewArray elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (before == null) {
                        before = JavaTemplate.builder("new String[]{}")
                                .bindType("java.lang.String[]").build();
                    }
                    if ((matcher = before.matcher(getCursor())).find()) {
                        if (after == null) {
                            after = JavaTemplate.builder("new String[0]")
                                    .bindType("java.lang.String[]").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace()),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES
                        );
                    }
                    return super.visitNewArray(elem, ctx);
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
