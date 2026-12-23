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
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

class MethodMatcherGuardTest implements RewriteTest {

    @DocumentExample
    @Test
    void matchesCallResolvedToAnotherOverload() {
        rewriteRun(
                spec -> spec.recipe(new AppendObjectRecipe()),
                java(
                        """
                                class A {
                                    StringBuilder test(StringBuilder sb, String s) {
                                        return sb.append(s);
                                    }
                                }
                                """,
                        """
                                class A {
                                    StringBuilder test(StringBuilder sb, String s) {
                                        return sb.insert(sb.length(), s);
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void matchesCallResolvedToAnOverride() {
        rewriteRun(
                spec -> spec.recipe(new FindListAddRecipe()),
                java(
                        """
                                import java.util.ArrayList;

                                class A {
                                    boolean test(ArrayList<String> list, String s) {
                                        return list.add(s);
                                    }
                                }
                                """,
                        """
                                import java.util.ArrayList;

                                class A {
                                    boolean test(ArrayList<String> list, String s) {
                                        return /*~~>*/list.add(s);
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void matchesConstructorCall() {
        rewriteRun(
                spec -> spec.recipe(new NestedPreconditionsRecipe()),
                java(
                        """
                                import java.util.HashMap;
                                import java.util.Map;

                                class A {
                                    Map test() {
                                        return new HashMap(16);
                                    }
                                }
                                """,
                        """
                                import java.util.Hashtable;
                                import java.util.Map;

                                class A {
                                    Map test() {
                                        return new Hashtable(16);
                                    }
                                }
                                """
                )
        );
    }
}
