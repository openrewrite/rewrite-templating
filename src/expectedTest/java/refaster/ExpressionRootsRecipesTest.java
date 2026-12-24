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

class ExpressionRootsRecipesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new ExpressionRootsRecipes());
    }

    @DocumentExample
    @Test
    void matchesEachRootKind() {
        rewriteRun(
                java(
                        """
                                import java.util.List;
                                import java.util.Objects;
                                import java.util.function.Function;

                                class A {
                                    void test(List<String> list, int i, Object o) {
                                        Function<Object, String> f = Objects::toString;
                                        Object element = list.toArray()[i];
                                        int abs = (int) Math.abs(i);
                                        boolean isString = o instanceof String;
                                        String[] empty = new String[]{};
                                    }
                                }
                                """,
                        """
                                import java.util.List;
                                import java.util.function.Function;

                                class A {
                                    void test(List<String> list, int i, Object o) {
                                        Function<Object, String> f = String::valueOf;
                                        Object element = list.get(i);
                                        int abs = Math.abs(i);
                                        boolean isString = String.class.isInstance(o);
                                        String[] empty = new String[0];
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void skipsOtherNodesOfTheSameKind() {
        rewriteRun(
                java(
                        """
                                import java.util.List;
                                import java.util.Objects;
                                import java.util.function.Function;
                                import java.util.function.Predicate;

                                class A {
                                    void test(List<String> list, Object[] array, int i, long l, Object o) {
                                        Predicate<Object> p = Objects::isNull;
                                        Object element = array[i];
                                        int narrowed = (int) Math.abs(l);
                                        boolean isNumber = o instanceof Number;
                                        String[] one = new String[]{"a"};
                                    }
                                }
                                """
                )
        );
    }
}
