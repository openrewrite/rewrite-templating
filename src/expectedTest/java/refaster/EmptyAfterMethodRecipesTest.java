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

class EmptyAfterMethodRecipesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new EmptyAfterMethodRecipes.MethodInvocationRecipe());
    }

    @DocumentExample
    @Test
    void removesImportOfDeletedStatement() {
        rewriteRun(
          java(
            """
              import java.nio.charset.StandardCharsets;

              class A {
                  void method() {
                      System.out.println(StandardCharsets.UTF_8.name());
                  }
              }
              """,
            """
              class A {
                  void method() {
                  }
              }
              """
          )
        );
    }

    @Test
    void removesStatementOfBlockOrCase() {
        rewriteRun(
          java(
            """
              class A {
                  void method(int i) {
                      if (i > 0) {
                          System.out.println("if");
                      }
                      Runnable r = () -> {
                          System.out.println("lambda");
                      };
                      switch (i) {
                          case 1:
                              System.out.println("case");
                              break;
                      }
                  }
              }
              """,
            """
              class A {
                  void method(int i) {
                      if (i > 0) {
                      }
                      Runnable r = () -> {
                      };
                      switch (i) {
                          case 1:
                              break;
                      }
                  }
              }
              """
          )
        );
    }

    @Test
    void keepsStatementThatItsParentNeeds() {
        rewriteRun(
          java(
            """
              class A {
                  void method(boolean b) {
                      Runnable r = () -> System.out.println("lambda");
                      if (b) System.out.println("if");
                      else System.out.println("else");
                      for (int i = 0; i < 3; i++) System.out.println("for");
                      for (String s : new String[0]) System.out.println("for each");
                      while (b) System.out.println("while");
                      do System.out.println("do"); while (b);
                      label: System.out.println("label");
                  }
              }
              """
          )
        );
    }
}
