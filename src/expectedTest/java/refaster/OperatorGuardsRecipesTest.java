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

class OperatorGuardsRecipesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new OperatorGuardsRecipes());
    }

    @DocumentExample
    @Test
    void matchesOperatorsAndOperands() {
        rewriteRun(
                java(
                        """
                                import java.util.Objects;

                                class A {
                                    void test(Object o, String s, int i, int j, boolean b, boolean c) {
                                        boolean isNull = Objects.isNull(o) == true;
                                        boolean empty = s.length() == 0;
                                        boolean atLeast = !(i < j);
                                        boolean same = !!b;
                                        boolean differ = c ? !b : b;
                                    }
                                }
                                """,
                        """
                                class A {
                                    void test(Object o, String s, int i, int j, boolean b, boolean c) {
                                        boolean isNull = o == null;
                                        boolean empty = s.isEmpty();
                                        boolean atLeast = i >= j;
                                        boolean same = b;
                                        boolean differ = c != b;
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void matchesParenthesizedOperands() {
        rewriteRun(
                java(
                        """
                                import java.util.Objects;

                                class A {
                                    void test(Object o, String s, int i, int j, boolean b, boolean c) {
                                        boolean isNull = (Objects.isNull(o)) == (true);
                                        boolean empty = (s.length()) == 0;
                                        boolean atLeast = !((i < j));
                                        boolean same = !(!b);
                                        boolean differ = c ? (!b) : b;
                                    }
                                }
                                """,
                        """
                                class A {
                                    void test(Object o, String s, int i, int j, boolean b, boolean c) {
                                        boolean isNull = o == null;
                                        boolean empty = s.isEmpty();
                                        boolean atLeast = i >= j;
                                        boolean same = b;
                                        boolean differ = c != b;
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void skipsOtherOperatorsAndOperands() {
        rewriteRun(
                java(
                        """
                                import java.util.Objects;

                                class A {
                                    void test(Object o, String s, int i, int j, boolean b, boolean c) {
                                        boolean notNull = Objects.isNull(o) == false;
                                        boolean nonNull = Objects.nonNull(o) == true;
                                        boolean swapped = true == Objects.isNull(o);
                                        boolean notEmpty = s.length() != 0;
                                        boolean single = s.length() == 1;
                                        boolean atMost = !(i > j);
                                        int negated = -(-i);
                                        boolean other = c ? b : !b;
                                    }
                                }
                                """
                )
        );
    }
}
