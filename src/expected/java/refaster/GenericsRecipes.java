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
import org.openrewrite.marker.SearchResult;

import javax.annotation.Generated;
import java.util.*;

import static org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor.EmbeddingOption.*;

/**
 * OpenRewrite recipes created for Refaster template {@code refaster.Generics}.
 */
@SuppressWarnings("all")
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class GenericsRecipes extends Recipe {
    /**
     * Instantiates a new instance.
     */
    public GenericsRecipes() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "`Generics` Refaster recipes";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Refaster template recipes for `refaster.Generics`.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        return Arrays.asList(
                new FirstElementRecipe(),
                new EmptyCollectionsRecipe(),
                new WilcardsRecipe(),
                new AnnotatedRecipe(),
                new LambdaReferencesRecipe(),
                new SameTypeVariableRecipe(),
                new EqualsTypeVariableRecipe(),
                new ChainedReferenceComparisonRecipe()
        );
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Generics.FirstElement}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class FirstElementRecipe extends Recipe {

        private static final MethodMatcher ITERATOR_NEXT = new MethodMatcher("java.util.Iterator next(..)", true);
        private static final MethodMatcher LIST_ITERATOR = new MethodMatcher("java.util.List iterator(..)", true);

        /**
         * Instantiates a new instance.
         */
        public FirstElementRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Generics.FirstElement`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class FirstElement {\n    \n    @BeforeTemplate\n    String before(List<String> l) {\n        return l.iterator().next();\n    }\n    \n    @AfterTemplate\n    String after(List<String> l) {\n        return l.get(0);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (ITERATOR_NEXT.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{l:any(java.util.List<java.lang.String>)}.iterator().next()")
                                    .bindType("java.lang.String").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{l:any(java.util.List<java.lang.String>)}.get(0)")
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
                            new UsesType<>("java.util.List", true),
                            new UsesMethod<>(ITERATOR_NEXT),
                            new UsesMethod<>(LIST_ITERATOR),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Generics.EmptyCollections}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class EmptyCollectionsRecipe extends Recipe {

        private static final MethodMatcher COLLECTIONS_EMPTY_LIST = new MethodMatcher("java.util.Collections emptyList(..)", true);
        private static final MethodMatcher COLLECTIONS_EMPTY_MAP = new MethodMatcher("java.util.Collections emptyMap(..)", true);
        private static final MethodMatcher MAP_VALUES = new MethodMatcher("java.util.Map values(..)", true);
        private static final MethodMatcher NEW_ARRAY_LIST = new MethodMatcher("java.util.ArrayList <init>(..)", true);
        private static final MethodMatcher NEW_HASH_MAP = new MethodMatcher("java.util.HashMap <init>(..)", true);

        /**
         * Instantiates a new instance.
         */
        public EmptyCollectionsRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Generics.EmptyCollections`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class EmptyCollections<K, T> {\n    \n    @BeforeTemplate\n    List<T> emptyList() {\n        return Collections.emptyList();\n    }\n    \n    @BeforeTemplate\n    Collection<T> emptyMap() {\n        return Collections.<K, T>emptyMap().values();\n    }\n    \n    @BeforeTemplate\n    List<T> newList() {\n        return new ArrayList<>();\n    }\n    \n    @BeforeTemplate\n    Map<K, T> newMap() {\n        return new HashMap<>();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate emptyList;
                JavaTemplate emptyMap;
                JavaTemplate newList;
                JavaTemplate newMap;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (COLLECTIONS_EMPTY_LIST.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (emptyList == null) {
                            emptyList = JavaTemplate.builder("java.util.Collections.emptyList()")
                                    .bindType("java.util.List<T>")
                                    .genericTypes("K", "T").build();
                        }
                        if ((matcher = emptyList.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    if (MAP_VALUES.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (emptyMap == null) {
                            emptyMap = JavaTemplate.builder("java.util.Collections.<K, T>emptyMap().values()")
                                    .bindType("java.util.Collection<T>")
                                    .genericTypes("K", "T").build();
                        }
                        if ((matcher = emptyMap.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

                @Override
                public J visitNewClass(J.NewClass elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (NEW_ARRAY_LIST.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (newList == null) {
                            newList = JavaTemplate.builder("new java.util.ArrayList<>()")
                                    .bindType("java.util.List<T>")
                                    .genericTypes("K", "T").build();
                        }
                        if ((matcher = newList.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    if (NEW_HASH_MAP.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (newMap == null) {
                            newMap = JavaTemplate.builder("new java.util.HashMap<>()")
                                    .bindType("java.util.Map<K, T>")
                                    .genericTypes("K", "T").build();
                        }
                        if ((matcher = newMap.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    return super.visitNewClass(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true)),
                            Preconditions.or(
                                    Preconditions.and(
                                            new UsesType<>("java.util.ArrayList", true),
                                            new UsesType<>("java.util.List", true),
                                            new UsesMethod<>(NEW_ARRAY_LIST)
                                    ),
                                    Preconditions.and(
                                            new UsesType<>("java.util.Collection", true),
                                            new UsesType<>("java.util.Collections", true),
                                            new UsesMethod<>(COLLECTIONS_EMPTY_MAP),
                                            new UsesMethod<>(MAP_VALUES)
                                    ),
                                    Preconditions.and(
                                            new UsesType<>("java.util.Collections", true),
                                            new UsesType<>("java.util.List", true),
                                            new UsesMethod<>(COLLECTIONS_EMPTY_LIST)
                                    ),
                                    Preconditions.and(
                                            new UsesType<>("java.util.HashMap", true),
                                            new UsesType<>("java.util.Map", true),
                                            new UsesMethod<>(NEW_HASH_MAP)
                                    )
                            )
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Generics.Wilcards}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class WilcardsRecipe extends Recipe {

        private static final MethodMatcher COMPARATOR_THEN_COMPARING_INT = new MethodMatcher("java.util.Comparator thenComparingInt(..)", true);

        /**
         * Instantiates a new instance.
         */
        public WilcardsRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Generics.Wilcards`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class Wilcards<T> {\n    \n    @BeforeTemplate\n    Comparator<?> wilcard1(Comparator<?> cmp) {\n        return cmp.thenComparingInt(null);\n    }\n    \n    @BeforeTemplate\n    Comparator<? extends Number> wilcard2(Comparator<? extends Number> cmp) {\n        return cmp.thenComparingInt(null);\n    }\n    \n    @BeforeTemplate\n    Comparator<T> wilcard3(Comparator<T> cmp) {\n        return cmp.thenComparingInt(null);\n    }\n    \n    @BeforeTemplate\n    Comparator<? extends T> wilcard4(Comparator<? extends T> cmp) {\n        return cmp.thenComparingInt(null);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate wilcard1;
                JavaTemplate wilcard2;
                JavaTemplate wilcard3;
                JavaTemplate wilcard4;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (COMPARATOR_THEN_COMPARING_INT.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, null)) {
                        if (wilcard1 == null) {
                            wilcard1 = JavaTemplate.builder("#{cmp:any(java.util.Comparator<?>)}.thenComparingInt(null)")
                                    .bindType("java.util.Comparator<?>")
                                    .genericTypes("T").build();
                        }
                        if ((matcher = wilcard1.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    if (COMPARATOR_THEN_COMPARING_INT.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, null)) {
                        if (wilcard2 == null) {
                            wilcard2 = JavaTemplate.builder("#{cmp:any(java.util.Comparator<? extends java.lang.Number>)}.thenComparingInt(null)")
                                    .bindType("java.util.Comparator<? extends java.lang.Number>")
                                    .genericTypes("T").build();
                        }
                        if ((matcher = wilcard2.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    if (COMPARATOR_THEN_COMPARING_INT.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, null)) {
                        if (wilcard3 == null) {
                            wilcard3 = JavaTemplate.builder("#{cmp:any(java.util.Comparator<T>)}.thenComparingInt(null)")
                                    .bindType("java.util.Comparator<T>")
                                    .genericTypes("T").build();
                        }
                        if ((matcher = wilcard3.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    if (COMPARATOR_THEN_COMPARING_INT.matches(elem) && hasArgumentCount(elem, 1) && hasLiteralArgument(elem, 0, null)) {
                        if (wilcard4 == null) {
                            wilcard4 = JavaTemplate.builder("#{cmp:any(java.util.Comparator<? extends T>)}.thenComparingInt(null)")
                                    .bindType("java.util.Comparator<? extends T>")
                                    .genericTypes("T").build();
                        }
                        if ((matcher = wilcard4.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.util.Comparator", true),
                            new UsesMethod<>(COMPARATOR_THEN_COMPARING_INT),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Generics.Annotated}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class AnnotatedRecipe extends Recipe {

        private static final MethodMatcher LIST_EQUALS = new MethodMatcher("java.util.List equals(..)", true);

        /**
         * Instantiates a new instance.
         */
        public AnnotatedRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Generics.Annotated";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Generics with annotations.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (LIST_EQUALS.matches(elem) && hasArgumentCount(elem, 1)) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{a:any(java.util.List<? extends java.lang.Void>)}.equals(#{b:any(java.util.List<? extends T>)})")
                                    .genericTypes("T extends java.lang.Number").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.util.List", true),
                            new UsesMethod<>(LIST_EQUALS),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Generics.LambdaReferences}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class LambdaReferencesRecipe extends Recipe {

        private static final MethodMatcher OBJECT_TO_STRING = new MethodMatcher("java.lang.Object toString(..)", true);

        /**
         * Instantiates a new instance.
         */
        public LambdaReferencesRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Generics.LambdaReferences`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class LambdaReferences<T> {\n    \n    @BeforeTemplate\n    Function<T, String> lambda() {\n        return (e)->e.toString();\n    }\n    \n    @BeforeTemplate\n    Function<T, String> reference() {\n        return T::toString;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate lambda;
                JavaTemplate reference;

                @Override
                public J visitLambda(J.Lambda elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (lambda == null) {
                        lambda = JavaTemplate.builder("(e)->e.toString()")
                                .bindType("java.util.function.Function<T, java.lang.String>")
                                .genericTypes("T").build();
                    }
                    if ((matcher = lambda.matcher(getCursor())).find()) {
                        return SearchResult.found(elem);
                    }
                    return super.visitLambda(elem, ctx);
                }

                @Override
                public J visitMemberReference(J.MemberReference elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (reference == null) {
                        reference = JavaTemplate.builder("T::toString")
                                .bindType("java.util.function.Function<T, java.lang.String>")
                                .genericTypes("T").build();
                    }
                    if ((matcher = reference.matcher(getCursor())).find()) {
                        return SearchResult.found(elem);
                    }
                    return super.visitMemberReference(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.util.function.Function", true),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Generics.SameTypeVariable}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class SameTypeVariableRecipe extends Recipe {

        private static final MethodMatcher ABSTRACT_BOOLEAN_ASSERT_IS_FALSE = new MethodMatcher("org.assertj.core.api.AbstractBooleanAssert isFalse(..)", true);
        private static final MethodMatcher ABSTRACT_BOOLEAN_ASSERT_IS_TRUE = new MethodMatcher("org.assertj.core.api.AbstractBooleanAssert isTrue(..)", true);
        private static final MethodMatcher ASSERTIONS_ASSERT_THAT = new MethodMatcher("org.assertj.core.api.Assertions assertThat(..)", true);

        /**
         * Instantiates a new instance.
         */
        public SameTypeVariableRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Generics.SameTypeVariable`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class SameTypeVariable<T> {\n    \n    @BeforeTemplate\n    AbstractBooleanAssert<?> before(T actual, T expected) {\n        return Refaster.anyOf(assertThat(actual == expected).isTrue(), assertThat(actual != expected).isFalse());\n    }\n    \n    @AfterTemplate\n    ObjectAssert<T> after(T actual, T expected) {\n        return assertThat(actual).isSameAs(expected);\n    }\n}\n```\n.";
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
                    if (!isAssignableToTargetType("org.assertj.core.api.ObjectAssert")) {
                        return super.visitMethodInvocation(elem, ctx);
                    }
                    if (ABSTRACT_BOOLEAN_ASSERT_IS_TRUE.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (before$0 == null) {
                            before$0 = JavaTemplate.builder("org.assertj.core.api.Assertions.assertThat(#{actual:any(T)} == #{expected:any(T)}).isTrue()")
                                    .bindType("org.assertj.core.api.AbstractBooleanAssert<?>")
                                    .genericTypes("T")
                                    .javaParser(JavaParser.fromJavaVersion().classpathFromResources(ctx, "assertj-core-3"))
                                    .build();
                        }
                        if ((matcher = before$0.matcher(getCursor())).find()) {
                            if (anyPrimitive(matcher.parameter(0), matcher.parameter(1))) {
                                return super.visitMethodInvocation(elem, ctx);
                            }
                            if (after == null) {
                                after = JavaTemplate.builder("org.assertj.core.api.Assertions.assertThat(#{actual:any(T)}).isSameAs(#{expected:any(T)})")
                                        .bindType("org.assertj.core.api.ObjectAssert<T>")
                                        .genericTypes("T")
                                        .javaParser(JavaParser.fromJavaVersion().classpathFromResources(ctx, "assertj-core-3"))
                                        .build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES
                            );
                        }
                    }
                    if (ABSTRACT_BOOLEAN_ASSERT_IS_FALSE.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (before$1 == null) {
                            before$1 = JavaTemplate.builder("org.assertj.core.api.Assertions.assertThat(#{actual:any(T)} != #{expected:any(T)}).isFalse()")
                                    .bindType("org.assertj.core.api.AbstractBooleanAssert<?>")
                                    .genericTypes("T")
                                    .javaParser(JavaParser.fromJavaVersion().classpathFromResources(ctx, "assertj-core-3"))
                                    .build();
                        }
                        if ((matcher = before$1.matcher(getCursor())).find()) {
                            if (anyPrimitive(matcher.parameter(0), matcher.parameter(1))) {
                                return super.visitMethodInvocation(elem, ctx);
                            }
                            if (after == null) {
                                after = JavaTemplate.builder("org.assertj.core.api.Assertions.assertThat(#{actual:any(T)}).isSameAs(#{expected:any(T)})")
                                        .bindType("org.assertj.core.api.ObjectAssert<T>")
                                        .genericTypes("T")
                                        .javaParser(JavaParser.fromJavaVersion().classpathFromResources(ctx, "assertj-core-3"))
                                        .build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0), matcher.parameter(1)),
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
                            new UsesType<>("org.assertj.core.api.AbstractBooleanAssert", true),
                            new UsesMethod<>(ASSERTIONS_ASSERT_THAT),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true)),
                            Preconditions.or(
                                    new UsesMethod<>(ABSTRACT_BOOLEAN_ASSERT_IS_FALSE),
                                    new UsesMethod<>(ABSTRACT_BOOLEAN_ASSERT_IS_TRUE)
                            )
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code Generics.EqualsTypeVariable}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class EqualsTypeVariableRecipe extends Recipe {

        private static final MethodMatcher OBJECTS_EQUALS = new MethodMatcher("java.util.Objects equals(..)", true);

        /**
         * Instantiates a new instance.
         */
        public EqualsTypeVariableRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Generics.EqualsTypeVariable`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class EqualsTypeVariable<T> {\n    \n    @BeforeTemplate\n    boolean before(T actual, T expected) {\n        return Objects.equals(actual, expected);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (OBJECTS_EQUALS.matches(elem) && hasArgumentCount(elem, 2)) {
                        if (before == null) {
                            before = JavaTemplate.builder("java.util.Objects.equals(#{actual:any(T)}, #{expected:any(T)})")
                                    .genericTypes("T").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            return SearchResult.found(elem);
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
     * OpenRewrite recipe created for Refaster template {@code Generics.ChainedReferenceComparison}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class ChainedReferenceComparisonRecipe extends Recipe {

        private static final MethodMatcher OBJECT_EQUALS = new MethodMatcher("java.lang.Object equals(..)", true);

        /**
         * Instantiates a new instance.
         */
        public ChainedReferenceComparisonRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `Generics.ChainedReferenceComparison`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class ChainedReferenceComparison<T> {\n    \n    @BeforeTemplate\n    boolean before(T a, T b, T c, T d) {\n        return a == b && b != c && d.equals(a);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.And && isBinary(elem.getLeft(), J.Binary.Type.And) && isCall(elem.getRight(), OBJECT_EQUALS, 1)) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{a:any(T)} == #{b:any(T)} && #{b} != #{c:any(T)} && #{d:any(T)}.equals(#{a})")
                                    .genericTypes("T").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (anyPrimitive(matcher.parameter(0), matcher.parameter(1), matcher.parameter(2))) {
                                return super.visitBinary(elem, ctx);
                            }
                            return SearchResult.found(elem);
                        }
                    }
                    return super.visitBinary(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesMethod<>(OBJECT_EQUALS),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

}
