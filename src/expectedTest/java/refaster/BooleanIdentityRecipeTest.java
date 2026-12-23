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

class BooleanIdentityRecipeTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new BooleanIdentityRecipe());
    }

    @DocumentExample
    @Test
    void eitherArgumentCanBeTheLiteral() {
        rewriteRun(
                java(
                        """
                                class A {
                                    boolean left(boolean b) {
                                        return Boolean.logicalAnd(true, b);
                                    }

                                    boolean or(boolean b) {
                                        return Boolean.logicalOr(false, b);
                                    }

                                    boolean right(boolean b) {
                                        return Boolean.logicalAnd(b, ((true)));
                                    }
                                }
                                """,
                        """
                                class A {
                                    boolean left(boolean b) {
                                        return b;
                                    }

                                    boolean or(boolean b) {
                                        return b;
                                    }

                                    boolean right(boolean b) {
                                        return b;
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void visitsNestedCallsWhenTheOuterCallDoesNotMatch() {
        rewriteRun(
                java(
                        """
                                class A {
                                    boolean test(boolean b) {
                                        return Boolean.logicalAnd(Boolean.logicalAnd(b, true), false);
                                    }
                                }
                                """,
                        """
                                class A {
                                    boolean test(boolean b) {
                                        return Boolean.logicalAnd(b, false);
                                    }
                                }
                                """
                )
        );
    }
}
