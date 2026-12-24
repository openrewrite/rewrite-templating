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

class RemoveCharsetFromGetBytesRecipeTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new RemoveCharsetFromGetBytesRecipe());
    }

    @DocumentExample
    @Test
    void removesImportOfArgumentType() {
        rewriteRun(
                java(
                        """
                                import java.nio.charset.StandardCharsets;

                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes(StandardCharsets.UTF_8);
                                    }
                                }
                                """,
                        """
                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void removesStaticImportOfArgument() {
        rewriteRun(
                java(
                        """
                                import static java.nio.charset.StandardCharsets.UTF_8;

                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes(UTF_8);
                                    }
                                }
                                """,
                        """
                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void removesImportOfNestedArgumentType() {
        rewriteRun(
                java(
                        """
                                import java.nio.charset.Charset;

                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes(Charset.forName("UTF-8"));
                                    }
                                }
                                """,
                        """
                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void keepsImportStillInUse() {
        rewriteRun(
                java(
                        """
                                import java.nio.charset.Charset;
                                import java.nio.charset.StandardCharsets;

                                class A {
                                    Charset charset = StandardCharsets.UTF_8;

                                    byte[] method(String s) {
                                        return s.getBytes(StandardCharsets.UTF_8);
                                    }
                                }
                                """,
                        """
                                import java.nio.charset.Charset;
                                import java.nio.charset.StandardCharsets;

                                class A {
                                    Charset charset = StandardCharsets.UTF_8;

                                    byte[] method(String s) {
                                        return s.getBytes();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void keepsImportOfArgumentThatIsNotRemoved() {
        rewriteRun(
                java(
                        """
                                import java.util.Locale;

                                class A {
                                    byte[] method(String s) {
                                        return s.toUpperCase(Locale.ROOT).getBytes(java.nio.charset.StandardCharsets.UTF_8);
                                    }
                                }
                                """,
                        """
                                import java.util.Locale;

                                class A {
                                    byte[] method(String s) {
                                        return s.toUpperCase(Locale.ROOT).getBytes();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void leavesUnrelatedUnusedImportAlone() {
        rewriteRun(
                java(
                        """
                                import java.nio.charset.StandardCharsets;
                                import java.util.List;

                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes(StandardCharsets.UTF_8);
                                    }
                                }
                                """,
                        """
                                import java.util.List;

                                class A {
                                    byte[] method(String s) {
                                        return s.getBytes();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void unfoldsStarImportLikeOtherImportRemovals() {
        rewriteRun(
                java(
                        """
                                import java.nio.charset.*;

                                class A {
                                    CharsetEncoder encoder;

                                    byte[] method(String s) {
                                        return s.getBytes(StandardCharsets.UTF_8);
                                    }
                                }
                                """,
                        """
                                import java.nio.charset.CharsetEncoder;

                                class A {
                                    CharsetEncoder encoder;

                                    byte[] method(String s) {
                                        return s.getBytes();
                                    }
                                }
                                """
                )
        );
    }
}
