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
package org.openrewrite.java.template;

import com.google.common.collect.ImmutableMap;
import com.google.errorprone.refaster.annotation.AfterTemplate;
import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;
import jakarta.annotation.Generated;
import org.assertj.core.api.Assertions;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openrewrite.Recipe;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.template.processor.RefasterTemplateProcessor;
import org.openrewrite.java.template.processor.TypeAwareProcessor;
import org.opentest4j.MultipleFailuresError;
import org.slf4j.Logger;
import tech.picnic.errorprone.refaster.annotation.OnlineDocumentation;

import javax.annotation.security.RolesAllowed;
import javax.tools.JavaFileObject;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.Arrays;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static com.google.testing.compile.Compiler.javac;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.openrewrite.java.template.Fixtures.expected;
import static org.openrewrite.java.template.Fixtures.fixture;

class RefasterTemplateProcessorTest {
    @ParameterizedTest
    @ValueSource(strings = {
            "AppendObject",
            "AssertThatIsNull",
            "BooleanIdentity",
            "CharacterEscapeAnnotation",
            "ClasspathFromResourcesTransitive",
            "ComplexGenerics",
            "FindListAdd",
            "MatchOrder",
            "MethodThrows",
            "MultilineAfterTemplate",
            "MultimapGet",
            "NestedPreconditions",
            "NewBufferedWriter",
            "OrElseGetGet",
            "ParameterOrder",
            "RemoveCharsetFromGetBytes",
            "SimplifyBooleans",
            "StringArrays",
            "StringIsEmptyPredicate",
            "TwoVisitMethods",
            "UseStringIsEmpty"
    })
    void generateRecipe(String recipeName) {
        Compilation compilation = compileFixture("refaster/" + recipeName + ".java");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadNoteCount(0);
        assertThatGeneratedSourceFileMatchesExpected(compilation,
                "refaster/" + recipeName + "Recipe",
                "refaster/" + recipeName + "Recipe.java");
    }

    @Test
    void generateRecipeInDefaultPackage() {
        Compilation compilation = compileFixture("UnnamedPackage.java");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadNoteCount(0);
        assertThatGeneratedSourceFileMatchesExpected(compilation, "UnnamedPackageRecipe", "UnnamedPackageRecipe.java");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "InvalidRecipe",
    })
    void skipRecipeGeneration(String recipeName) {
        Compilation compilation = compileFixture("refaster/" + recipeName + ".java");
        assertThat(compilation).succeeded();
        assertEquals(0, compilation.generatedSourceFiles().size(), "Should not generate recipe for " + recipeName);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "EmptyAfterMethod",
            "Escapes",
            "ExpressionRoots",
            "Generics",
            "Lambdas",
            "Matching",
            "MethodInvocationGuards",
            "MultipleDereferences",
            "NoGuavaRefaster",
            "OperatorGuards",
            "Parameters",
            "PicnicRules",
            "PreconditionsVerifier",
            "RefasterAnyOf",
            "RefasterVarargs",
            "ShouldAddImports",
            "ShouldSupportNestedClasses",
            "SimplifyTernary",
            "SuppressedWarningsAsTags"
    })
    void nestedRecipes(String recipeName) {
        Compilation compilation = compileFixture("refaster/" + recipeName + ".java");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadNoteCount(0);
        assertThatGeneratedSourceFileMatchesExpected(compilation,
                "refaster/" + recipeName + "Recipes",
                "refaster/" + recipeName + "Recipes.java");
    }

    @Test
    void missingArguments() {
        Compilation compilation = compileFixture("refaster/MissingArguments.java");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadNoteContaining("@AfterTemplate defines arguments that are not present in all @BeforeTemplate methods");
        assertEquals(0, compilation.generatedSourceFiles().size(), "Must not generate recipe for missing arguments");
    }

    @Test
    void anonymousClassInBeforeTemplate() {
        Compilation compilation = compileFixture("refaster/AnonymousClass.java");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadNoteContaining("Anonymous classes in @BeforeTemplate are currently not supported");
        assertEquals(0, compilation.generatedSourceFiles().size(), "Must not generate recipe for anonymous class");
    }

    @Test
    void extraArguments() {
        Compilation compilation = compileFixture("refaster/ExtraArguments.java");
        assertThat(compilation).succeeded();
        assertEquals(1, compilation.generatedSourceFiles().size(), "Must generate recipe for discarded arguments");
    }

    @Test
    void annotatedUnusedArgument() {
        Compilation compilation = compileFixture("refaster/AnnotatedUnusedArgument.java");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadNoteContaining("Ignoring annotation org.openrewrite.java.template.Matches on unused parameter b");
        assertThat(compilation).hadNoteContaining("Ignoring annotation org.openrewrite.java.template.NotMatches on unused parameter c");
        assertEquals(1, compilation.generatedSourceFiles().size(), "Should warn but generate recipe for discarded arguments");
        assertThatGeneratedSourceFileMatchesExpected(compilation, "refaster/AnnotatedUnusedArgumentRecipe", "refaster/AnnotatedUnusedArgumentRecipe.java");
    }

    @Test
    void returnTypeWideningWarning() {
        Compilation compilation = compileFixture("refaster/PreconditionsVerifier.java");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadWarningContaining(
                "@AfterTemplate return type 'Object' is not a subtype of @BeforeTemplate return type 'String'. " +
                        "A runtime guard will skip matches where the wider type is incompatible with the surrounding context.");
    }

    @Test
    void returnTypeWideningWarningInEveryCompilation() {
        // Other tests compile the same template in this JVM, and that must not use up the warning
        String warning = "@AfterTemplate return type 'Object' is not a subtype of @BeforeTemplate return type 'String'.";
        assertThat(compileFixture("refaster/PreconditionsVerifier.java")).hadWarningContaining(warning);
        assertThat(compileFixture("refaster/PreconditionsVerifier.java")).hadWarningContaining(warning);
    }

    @Test
    void returnTypeWideningWarningSuppressed() {
        Compilation compilation = compile(
                fixture("refaster/PreconditionsVerifier.java"),
                new RefasterTemplateProcessor(),
                "-Arewrite.javaParserClasspathFrom=resources",
                "-Arewrite.suppressWarnings=true");
        assertThat(compilation).succeeded();
        assertFalse(compilation.warnings().stream().anyMatch(w ->
                        w.getMessage(null).contains("is not a subtype of @BeforeTemplate return type")),
                "Guard warning should be suppressed via -Arewrite.suppressWarnings=true");
    }

    @Test
    void jakartaGeneratedAnnotationOverride() throws IOException {
        Compilation compilation = compile(
                fixture("refaster/UseStringIsEmpty.java"),
                new RefasterTemplateProcessor(),
                "-Arewrite.generatedAnnotation=jakarta.annotation.Generated");
        assertThat(compilation).succeeded();
        assertThat(compilation).hadNoteCount(0);

        // Replace import in reference output file and compare with what's generated
        String source = Files.readString(Fixtures.EXPECTED.resolve("refaster/UseStringIsEmptyRecipe.java"))
                .replace("javax.annotation.Generated", "jakarta.annotation.Generated");
        JavaFileObject expectedSource = JavaFileObjects.forSourceString("refaster.UseStringIsEmptyRecipe", source);
        assertThat(compilation)
                .generatedSourceFile("refaster/UseStringIsEmptyRecipe")
                .hasSourceEquivalentTo(expectedSource);
    }

    private static Compilation compileFixture(String fixturePath) {
        return compile(
                fixture(fixturePath),
                new RefasterTemplateProcessor(),
                "-Arewrite.javaParserClasspathFrom=resources");
    }

    static Compilation compile(JavaFileObject javaFileObject, TypeAwareProcessor processor, Object... options) {
        return javac()
                .withProcessors(processor)
                .withClasspath(Arrays.asList(
                        fileForClass(AfterTemplate.class),
                        fileForClass(MethodInvocationMatcher.class),
                        fileForClass(OnlineDocumentation.class),
                        fileForClass(ImmutableMap.class),
                        fileForClass(Assertions.class),
                        fileForClass(org.junit.jupiter.api.Assertions.class),
                        fileForClass(Recipe.class),
                        fileForClass(JavaTemplate.class),
                        fileForClass(MultipleFailuresError.class),
                        fileForClass(Logger.class),
                        fileForClass(Primitive.class),
                        fileForClass(NullMarked.class),
                        fileForClass(Generated.class), // jakarta.annotation.Generated
                        fileForClass(RolesAllowed.class) // javax.annotation.Generated
                ))
                .withOptions(options)
                .compile(javaFileObject);
    }

    // As per https://github.com/google/auto/blob/auto-value-1.10.2/factory/src/test/java/com/google/auto/factory/processor/AutoFactoryProcessorTest.java#L99

    private static File fileForClass(Class<?> c) {
        URL url = c.getProtectionDomain().getCodeSource().getLocation();
        assert "file".equals(url.getProtocol()) || "jrt".equals(url.getProtocol()) : "Unexpected URL: " + url;
        return new File(url.getPath());
    }

    private static void assertThatGeneratedSourceFileMatchesExpected(Compilation compilation, String qualifiedName, String expectedPath) {
        JavaFileObject expectedSource = expected(expectedPath);

        // XXX Enable the following lines to overwrite the expected output files
//        try (java.io.Reader in = compilation.generatedSourceFile(qualifiedName).get().openReader(true);
//             java.io.Writer out = new java.io.FileWriter(Fixtures.EXPECTED.resolve(expectedPath).toFile())) {
//            char[] buffer = new char[1024];
//            int len;
//            while ((len = in.read(buffer)) >= 0) {
//                out.write(buffer, 0, len);
//            }
//            org.junit.jupiter.api.Assertions.fail("File was overwritten; check `git diff` instead!");
//        } catch (java.io.IOException e) {
//            throw new RuntimeException(e);
//        }

        assertThat(compilation)
                .generatedSourceFile(qualifiedName)
                .hasSourceEquivalentTo(expectedSource);
    }

}
