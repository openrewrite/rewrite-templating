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
 * OpenRewrite recipes created for Refaster template {@code refaster.ShouldAddImports}.
 */
@SuppressWarnings("all")
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class ShouldAddImportsRecipes extends Recipe {
    /**
     * Instantiates a new instance.
     */
    public ShouldAddImportsRecipes() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "`ShouldAddImports` Refaster recipes";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Refaster template recipes for `refaster.ShouldAddImports`.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        return Arrays.asList(
                new StringValueOfRecipe(),
                new ObjectsEqualsRecipe(),
                new StaticImportObjectsHashRecipe(),
                new FileExistsRecipe(),
                new FindStringIsEmptyRecipe()
        );
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ShouldAddImports.StringValueOf}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class StringValueOfRecipe extends Recipe {

        private static final MethodMatcher STRING_VALUE_OF = new MethodMatcher("java.lang.String valueOf(..)", true);

        /**
         * Instantiates a new instance.
         */
        public StringValueOfRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ShouldAddImports.StringValueOf`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class StringValueOf {\n    \n    @BeforeTemplate\n    String before(String s) {\n        return String.valueOf(s);\n    }\n    \n    @AfterTemplate\n    String after(String s) {\n        return Objects.toString(s);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (STRING_VALUE_OF.matches(elem) && hasArgumentCount(elem, 1)) {
                        if (before == null) {
                            before = JavaTemplate.builder("String.valueOf(#{s:any(java.lang.String)})")
                                    .bindType("java.lang.String").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("java.util.Objects.toString(#{s:any(java.lang.String)})")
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
                            new UsesMethod<>(STRING_VALUE_OF),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ShouldAddImports.ObjectsEquals}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class ObjectsEqualsRecipe extends Recipe {

        private static final MethodMatcher INTEGER_COMPARE = new MethodMatcher("java.lang.Integer compare(..)", true);
        private static final MethodMatcher OBJECTS_EQUALS = new MethodMatcher("java.util.Objects equals(..)", true);

        /**
         * Instantiates a new instance.
         */
        public ObjectsEqualsRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ShouldAddImports.ObjectsEquals`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class ObjectsEquals {\n    \n    @BeforeTemplate\n    boolean equals(int a, int b) {\n        return Objects.equals(a, b);\n    }\n    \n    @BeforeTemplate\n    boolean compareZero(int a, int b) {\n        return Integer.compare(a, b) == 0;\n    }\n    \n    @AfterTemplate\n    boolean isis(int a, int b) {\n        return a == b;\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate equals;
                JavaTemplate compareZero;
                JavaTemplate after;

                @Override
                public J visitBinary(J.Binary elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (elem.getOperator() == J.Binary.Type.Equal && isCall(elem.getLeft(), INTEGER_COMPARE, 2)) {
                        if (compareZero == null) {
                            compareZero = JavaTemplate.builder("Integer.compare(#{a:any(int)}, #{b:any(int)}) == 0").build();
                        }
                        if ((matcher = compareZero.matcher(getCursor())).find()) {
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
                    return super.visitBinary(elem, ctx);
                }

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (OBJECTS_EQUALS.matches(elem) && hasArgumentCount(elem, 2)) {
                        if (equals == null) {
                            equals = JavaTemplate.builder("java.util.Objects.equals(#{a:any(int)}, #{b:any(int)})").build();
                        }
                        if ((matcher = equals.matcher(getCursor())).find()) {
                            if (isStatementRequired()) {
                                return super.visitMethodInvocation(elem, ctx);
                            }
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
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true)),
                            Preconditions.or(
                                    new UsesMethod<>(INTEGER_COMPARE),
                                    Preconditions.and(
                                            new UsesType<>("java.util.Objects", true),
                                            new UsesMethod<>(OBJECTS_EQUALS)
                                    )
                            )
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ShouldAddImports.StaticImportObjectsHash}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class StaticImportObjectsHashRecipe extends Recipe {

        private static final MethodMatcher OBJECTS_HASH = new MethodMatcher("java.util.Objects hash(..)", true);

        /**
         * Instantiates a new instance.
         */
        public StaticImportObjectsHashRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ShouldAddImports.StaticImportObjectsHash`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class StaticImportObjectsHash {\n    \n    @BeforeTemplate\n    int before(String s) {\n        return hash(s);\n    }\n    \n    @AfterTemplate\n    int after(String s) {\n        return s.hashCode();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (OBJECTS_HASH.matches(elem)) {
                        if (before == null) {
                            before = JavaTemplate.builder("java.util.Objects.hash(#{s:any(java.lang.String)})").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("#{s:any(java.lang.String)}.hashCode()").build();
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
                            new UsesMethod<>(OBJECTS_HASH),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ShouldAddImports.FileExists}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class FileExistsRecipe extends Recipe {

        private static final MethodMatcher FILE_EXISTS = new MethodMatcher("java.io.File exists(..)", true);
        private static final MethodMatcher PATH_TO_FILE = new MethodMatcher("java.nio.file.Path toFile(..)", true);

        /**
         * Instantiates a new instance.
         */
        public FileExistsRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ShouldAddImports.FileExists`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class FileExists {\n    \n    @BeforeTemplate\n    boolean before(Path path) {\n        return path.toFile().exists();\n    }\n    \n    @AfterTemplate\n    @UseImportPolicy(value = ImportPolicy.STATIC_IMPORT_ALWAYS)\n    boolean after(Path path) {\n        return exists(path);\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                JavaTemplate after;

                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (FILE_EXISTS.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{path:any(java.nio.file.Path)}.toFile().exists()").build();
                        }
                        if ((matcher = before.matcher(getCursor())).find()) {
                            if (after == null) {
                                after = JavaTemplate.builder("java.nio.file.Files.exists(#{path:any(java.nio.file.Path)})").build();
                            }
                            return embed(
                                    after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                    getCursor(),
                                    ctx,
                                    SHORTEN_NAMES, SIMPLIFY_BOOLEANS, STATIC_IMPORT_ALWAYS
                            );
                        }
                    }
                    return super.visitMethodInvocation(elem, ctx);
                }

            };
            return Preconditions.check(
                    Preconditions.and(
                            new UsesType<>("java.nio.file.Path", true),
                            new UsesMethod<>(FILE_EXISTS),
                            new UsesMethod<>(PATH_TO_FILE),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

    /**
     * OpenRewrite recipe created for Refaster template {@code ShouldAddImports.FindStringIsEmpty}.
     */
    @SuppressWarnings("all")
    @NullMarked
    public static class FindStringIsEmptyRecipe extends Recipe {

        private static final MethodMatcher STRING_IS_EMPTY = new MethodMatcher("java.lang.String isEmpty(..)", true);

        /**
         * Instantiates a new instance.
         */
        public FindStringIsEmptyRecipe() {}

        @Override
        public String getDisplayName() {
            //language=markdown
            return "Refaster template `ShouldAddImports.FindStringIsEmpty`";
        }

        @Override
        public String getDescription() {
            //language=markdown
            return "Recipe created for the following Refaster template:\n```java\npublic static class FindStringIsEmpty {\n    \n    @BeforeTemplate\n    boolean before(String s) {\n        return s.isEmpty();\n    }\n}\n```\n.";
        }

        @Override
        public TreeVisitor<?, ExecutionContext> getVisitor() {
            JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
                JavaTemplate before;
                @Override
                public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                    JavaTemplate.Matcher matcher;
                    if (STRING_IS_EMPTY.matches(elem) && hasArgumentCount(elem, 0)) {
                        if (before == null) {
                            before = JavaTemplate.builder("#{s:any(java.lang.String)}.isEmpty()").build();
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
                            new UsesMethod<>(STRING_IS_EMPTY),
                            Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                            Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true))
                    ),
                    javaVisitor
            );
        }
    }

}
