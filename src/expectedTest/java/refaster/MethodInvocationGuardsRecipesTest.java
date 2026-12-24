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

class MethodInvocationGuardsRecipesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new MethodInvocationGuardsRecipes());
    }

    @DocumentExample
    @Test
    void matchesLiteralArguments() {
        rewriteRun(
                java(
                        """
                                import java.util.Objects;

                                class A {
                                    void test(String s, Object o) {
                                        boolean empty = s.equals("");
                                        boolean alsoEmpty = "".equals(s);
                                        boolean parenthesized = s.equals((""));
                                        boolean isNull = Objects.equals(o, null);
                                        int quote = s.indexOf('"');
                                        String[] parts = s.split("\\\\|");
                                        String formatted = String.format("%s", o);
                                        StringBuilder sb = new StringBuilder("");
                                    }
                                }
                                """,
                        """
                                import java.util.regex.Pattern;

                                class A {
                                    void test(String s, Object o) {
                                        boolean empty = s.isEmpty();
                                        boolean alsoEmpty = s.isEmpty();
                                        boolean parenthesized = s.isEmpty();
                                        boolean isNull = o == null;
                                        int quote = s.indexOf("\\"");
                                        String[] parts = s.split(Pattern.quote("|"));
                                        String formatted = String.valueOf(o);
                                        StringBuilder sb = new StringBuilder();
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void skipsOtherLiteralsAndArgumentCounts() {
        rewriteRun(
                java(
                        """
                                import java.util.Objects;

                                class A {
                                    void test(String s, Object o, Object p) {
                                        boolean blank = s.equals(" ");
                                        boolean same = Objects.equals(o, p);
                                        int apostrophe = s.indexOf('\\'');
                                        int quoteFrom = s.indexOf('"', 1);
                                        String[] parts = s.split("\\\\|", 2);
                                        String formatted = String.format("%s", o, p);
                                        StringBuilder sb = new StringBuilder(" ");
                                        StringBuilder sized = new StringBuilder(16);
                                    }
                                }
                                """
                )
        );
    }
}
