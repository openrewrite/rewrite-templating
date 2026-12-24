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

class RefasterAnyOfRecipesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new RefasterAnyOfRecipes());
    }

    @DocumentExample
    @Test
    void everyAlternativeOfStringIsEmpty() {
        rewriteRun(
                java(
                        """
                                class A {
                                    boolean lessThanOne(String s) {
                                        return s.length() < 1;
                                    }

                                    boolean equalsZero(String s) {
                                        return s.length() == 0;
                                    }
                                }
                                """,
                        """
                                class A {
                                    boolean lessThanOne(String s) {
                                        return s.isEmpty();
                                    }

                                    boolean equalsZero(String s) {
                                        return s.isEmpty();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void anyOfNestedInBinary() {
        rewriteRun(
                java(
                        """
                                class A {
                                    boolean atMostZero(String s) {
                                        return s.length() <= 0;
                                    }
                                }
                                """,
                        """
                                class A {
                                    boolean atMostZero(String s) {
                                        return s.isEmpty();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void everyAlternativeOfDurationBetween() {
        rewriteRun(
                java(
                        """
                                import java.time.Duration;
                                import java.time.OffsetDateTime;

                                class A {
                                    Duration instants(OffsetDateTime a, OffsetDateTime b) {
                                        return Duration.between(a.toInstant(), b.toInstant());
                                    }

                                    Duration epochSeconds(OffsetDateTime a, OffsetDateTime b) {
                                        return Duration.ofSeconds(b.toEpochSecond() - a.toEpochSecond());
                                    }
                                }
                                """,
                        """
                                import java.time.Duration;
                                import java.time.OffsetDateTime;

                                class A {
                                    Duration instants(OffsetDateTime a, OffsetDateTime b) {
                                        return Duration.between(a, b);
                                    }

                                    Duration epochSeconds(OffsetDateTime a, OffsetDateTime b) {
                                        return Duration.between(a, b);
                                    }
                                }
                                """
                )
        );
    }
}
