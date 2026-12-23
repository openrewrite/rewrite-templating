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

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

class ShouldAddImportsRecipesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new ShouldAddImportsRecipes());
    }

    @DocumentExample
    @Test
    void addsStaticImport() {
        rewriteRun(
                java(
                        """
                                import java.nio.file.Path;

                                class A {
                                    boolean pathExists(Path path) {
                                        return path.toFile().exists();
                                    }
                                }
                                """,
                        """
                                import java.nio.file.Path;

                                import static java.nio.file.Files.exists;

                                class A {
                                    boolean pathExists(Path path) {
                                        return exists(path);
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void addsImport() {
        rewriteRun(
                java(
                        """
                                class A {
                                    String copy(String s) {
                                        return String.valueOf(s);
                                    }
                                }
                                """,
                        """
                                import java.util.Objects;

                                class A {
                                    String copy(String s) {
                                        return Objects.toString(s);
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void removesUnusedImport() {
        rewriteRun(
                java(
                        """
                                import java.util.Objects;

                                class A {
                                    boolean same(int a, int b) {
                                        return Objects.equals(a, b);
                                    }

                                    boolean compareZero(int a, int b) {
                                        return Integer.compare(a, b) == 0;
                                    }
                                }
                                """,
                        """
                                class A {
                                    boolean same(int a, int b) {
                                        return a == b;
                                    }

                                    boolean compareZero(int a, int b) {
                                        return a == b;
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void marksSearchResult() {
        rewriteRun(
                java(
                        """
                                class A {
                                    boolean empty(String s) {
                                        return s.isEmpty();
                                    }
                                }
                                """,
                        """
                                class A {
                                    boolean empty(String s) {
                                        return /*~~>*/s.isEmpty();
                                    }
                                }
                                """
                )
        );
    }
}
