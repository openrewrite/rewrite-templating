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
 * OpenRewrite recipes created for Refaster template {@code refaster.RefasterAnyOf}.
 */
@SuppressWarnings("all")
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class RefasterAnyOfRecipes extends Recipe {
    /**
     * Instantiates a new instance.
     */
    public RefasterAnyOfRecipes() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "`RefasterAnyOf` Refaster recipes";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Refaster template recipes for `refaster.RefasterAnyOf`.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        return Arrays.asList(
                new StringIsEmptyRecipe(),
                new LengthAtMostZeroRecipe(),
                new EmptyListRecipe(),
                new NewStringFromCharArraySubSequenceRecipe(),
                new ChangeOrderParametersRecipe()
        );
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code RefasterAnyOf.StringIsEmpty}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class StringIsEmptyRecipe extends Recipe {

        private static final MethodMatcher STRING_LENGTH = new MethodMatcher("java.lang.String length(..)", true);

        /**
         * Instantiates a new instance.
         */
        public StringIsEmptyRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `RefasterAnyOf.StringIsEmpty`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class StringIsEmpty {\n    \n    @BeforeTemplate\n    boolean before(String s) {\n        return Refaster.anyOf(s.length() < 1, s.length() == 0);\n    }\n    \n    @AfterTemplate\n    boolean after(String s) {\n        return s.isEmpty();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before$0;
                JavaTemplate before$1;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.LessThan && isCall(elem.getLeft(), STRING_LENGTH, 0)) {
                        if (before$0 == null) {
                            before$0 = JavaTemplate.builder("#{s:any(java.lang.String)}.length() < 1").build();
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
                    if (elem.getOperator() == J.Binary.Type.Equal && isCall(elem.getLeft(), STRING_LENGTH, 0)) {
                        if (before$1 == null) {
                            before$1 = JavaTemplate.builder("#{s:any(java.lang.String)}.length() == 0").build();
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
     * OpenRewrite recipe created for Refaster template {@code RefasterAnyOf.LengthAtMostZero}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class LengthAtMostZeroRecipe extends Recipe {

        private static final MethodMatcher STRING_LENGTH = new MethodMatcher("java.lang.String length(..)", true);
        private static final MethodMatcher STRING_TO_STRING = new MethodMatcher("java.lang.String toString(..)", true);

        /**
         * Instantiates a new instance.
         */
        public LengthAtMostZeroRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `RefasterAnyOf.LengthAtMostZero`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class LengthAtMostZero {\n    \n    @BeforeTemplate\n    boolean before(String s) {\n        return Refaster.anyOf(s.length(), s.toString().length()) <= 0;\n    }\n    \n    @AfterTemplate\n    boolean after(String s) {\n        return s.isEmpty();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before$0;
                JavaTemplate before$1;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.LessThanOrEqual) {
                        if (before$0 == null) {
                            before$0 = JavaTemplate.builder("#{s:any(java.lang.String)}.length() <= 0").build();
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
                    if (elem.getOperator() == J.Binary.Type.LessThanOrEqual) {
                        if (before$1 == null) {
                            before$1 = JavaTemplate.builder("#{s:any(java.lang.String)}.toString().length() <= 0").build();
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
     * OpenRewrite recipe created for Refaster template {@code RefasterAnyOf.EmptyList}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class EmptyListRecipe extends Recipe {

        private static final MethodMatcher COLLECTIONS_EMPTY_LIST = new MethodMatcher("java.util.Collections emptyList(..)", true);
        private static final MethodMatcher NEW_LINKED_LIST = new MethodMatcher("java.util.LinkedList <init>(..)", true);

        /**
         * Instantiates a new instance.
         */
        public EmptyListRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `RefasterAnyOf.EmptyList`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class EmptyList {\n    \n    @BeforeTemplate\n    List before() {\n        return Refaster.anyOf(new LinkedList(), Collections.emptyList());\n    }\n    \n    @AfterTemplate\n    List after() {\n        return new java.util.ArrayList();\n    }\n}\n```\n.";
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
                    if (COLLECTIONS_EMPTY_LIST.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (before$1 == null) {
                            before$1 = JavaTemplate.builder("java.util.Collections.emptyList()")
                                    .bindType("java.util.List").build();
                        }
                        if ((matcher = before$1.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("new java.util.ArrayList()")
                                        .bindType("java.util.List").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace()),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

                @Override
                public J visitNewClass(J.NewClass elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (NEW_LINKED_LIST.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (before$0 == null) {
                            before$0 = JavaTemplate.builder("new java.util.LinkedList()")
                                    .bindType("java.util.List").build();
                        }
                        if ((matcher = before$0.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("new java.util.ArrayList()")
                                        .bindType("java.util.List").build();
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
                            new UsesType<>("java.util.List", true),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true)),
                            Preconditions.or(
                                    Preconditions.and(
                                            new UsesType<>("java.util.Collections", true),
                                            new UsesMethod<>(COLLECTIONS_EMPTY_LIST)
                                    ),
                                    Preconditions.and(
                                            new UsesType<>("java.util.LinkedList", true),
                                            new UsesMethod<>(NEW_LINKED_LIST)
                                    )
                            )
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code RefasterAnyOf.NewStringFromCharArraySubSequence}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class NewStringFromCharArraySubSequenceRecipe extends Recipe {

        private static final MethodMatcher STRING_COPY_VALUE_OF = new MethodMatcher("java.lang.String copyValueOf(..)", true);
        private static final MethodMatcher STRING_VALUE_OF = new MethodMatcher("java.lang.String valueOf(..)", true);

        /**
         * Instantiates a new instance.
         */
        public NewStringFromCharArraySubSequenceRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `RefasterAnyOf.NewStringFromCharArraySubSequence`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class NewStringFromCharArraySubSequence {\n    \n    @BeforeTemplate\n    String before(char[] data, int offset, int count) {\n        return Refaster.anyOf(String.valueOf(data, offset, count), String.copyValueOf(data, offset, count));\n    }\n    \n    @AfterTemplate\n    String after(char[] data, int offset, int count) {\n        return new String(data, offset, count);\n    }\n}\n```\n.";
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
                    if (STRING_VALUE_OF.matches(elem) && hasArgumentCount(elem, 3)) {
                        if (before$0 == null) {
                            before$0 = JavaTemplate.builder("String.valueOf(#{data:any(char[])}, #{offset:any(int)}, #{count:any(int)})")
                                    .bindType("java.lang.String").build();
                        }
                        if ((matcher = before$0.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("new String(#{data:any(char[])}, #{offset:any(int)}, #{count:any(int)})")
                                        .bindType("java.lang.String").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1), matcher.parameter(2)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    if (STRING_COPY_VALUE_OF.matches(elem) && hasArgumentCount(elem, 3)) {
                        if (before$1 == null) {
                            before$1 = JavaTemplate.builder("String.copyValueOf(#{data:any(char[])}, #{offset:any(int)}, #{count:any(int)})")
                                    .bindType("java.lang.String").build();
                        }
                        if ((matcher = before$1.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("new String(#{data:any(char[])}, #{offset:any(int)}, #{count:any(int)})")
                                        .bindType("java.lang.String").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1), matcher.parameter(2)),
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
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true)),
                            Preconditions.or(
                                    new UsesMethod<>(STRING_COPY_VALUE_OF),
                                    new UsesMethod<>(STRING_VALUE_OF)
                            )
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code RefasterAnyOf.ChangeOrderParameters}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class ChangeOrderParametersRecipe extends Recipe {

        private static final MethodMatcher DURATION_BETWEEN = new MethodMatcher("java.time.Duration between(..)", true);
        private static final MethodMatcher DURATION_OF_SECONDS = new MethodMatcher("java.time.Duration ofSeconds(..)", true);
        private static final MethodMatcher OFFSET_DATE_TIME_TO_EPOCH_SECOND = new MethodMatcher("java.time.OffsetDateTime toEpochSecond(..)", true);
        private static final MethodMatcher OFFSET_DATE_TIME_TO_INSTANT = new MethodMatcher("java.time.OffsetDateTime toInstant(..)", true);

        /**
         * Instantiates a new instance.
         */
        public ChangeOrderParametersRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `RefasterAnyOf.ChangeOrderParameters`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class ChangeOrderParameters {\n    \n    @BeforeTemplate\n    Duration before(OffsetDateTime a, OffsetDateTime b) {\n        return Refaster.anyOf(Duration.between(a.toInstant(), b.toInstant()), Duration.ofSeconds(b.toEpochSecond() - a.toEpochSecond()));\n    }\n    \n    @AfterTemplate\n    Duration after(OffsetDateTime a, OffsetDateTime b) {\n        return Duration.between(a, b);\n    }\n}\n```\n.";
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
                    if (DURATION_BETWEEN.matches(elem) && hasArgumentCount(elem, 2)) {
                        if (before$0 == null) {
                            before$0 = JavaTemplate.builder("java.time.Duration.between(#{a:any(java.time.OffsetDateTime)}.toInstant(), #{b:any(java.time.OffsetDateTime)}.toInstant())")
                                    .bindType("java.time.Duration").build();
                        }
                        if ((matcher = before$0.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("java.time.Duration.between(#{a:any(java.time.OffsetDateTime)}, #{b:any(java.time.OffsetDateTime)})")
                                        .bindType("java.time.Duration").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    if (DURATION_OF_SECONDS.matches(elem) && hasArgumentCount(elem, 1)) {
                        if (before$1 == null) {
                            before$1 = JavaTemplate.builder("java.time.Duration.ofSeconds(#{b:any(java.time.OffsetDateTime)}.toEpochSecond() - #{a:any(java.time.OffsetDateTime)}.toEpochSecond())")
                                    .bindType("java.time.Duration").build();
                        }
                        if ((matcher = before$1.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("java.time.Duration.between(#{a:any(java.time.OffsetDateTime)}, #{b:any(java.time.OffsetDateTime)})")
                                        .bindType("java.time.Duration").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(1), matcher.parameter(0)),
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
                            new UsesType<>("java.time.Duration", true),
                            new UsesType<>("java.time.OffsetDateTime", true),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true)),
                            Preconditions.or(
                                    Preconditions.and(
                                            new UsesMethod<>(DURATION_BETWEEN),
                                            new UsesMethod<>(OFFSET_DATE_TIME_TO_INSTANT)
                                    ),
                                    Preconditions.and(
                                            new UsesMethod<>(DURATION_OF_SECONDS),
                                            new UsesMethod<>(OFFSET_DATE_TIME_TO_EPOCH_SECOND)
                                    )
                            )
                    ),
                    javaVisitor
            );
        }
    }

}
