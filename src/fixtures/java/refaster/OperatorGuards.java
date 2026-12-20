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

import com.google.errorprone.refaster.annotation.AfterTemplate;
import com.google.errorprone.refaster.annotation.BeforeTemplate;

import java.util.Objects;

public class OperatorGuards {

    public static class IsNullComparedToTrue {
        @BeforeTemplate
        boolean before(Object o) {
            return Objects.isNull(o) == true;
        }

        @AfterTemplate
        boolean after(Object o) {
            return o == null;
        }
    }

    public static class LengthIsZero {
        @BeforeTemplate
        boolean before(String s) {
            return s.length() == 0;
        }

        @AfterTemplate
        boolean after(String s) {
            return s.isEmpty();
        }
    }

    public static class NotLessThan {
        @BeforeTemplate
        boolean before(int a, int b) {
            return !(a < b);
        }

        @AfterTemplate
        boolean after(int a, int b) {
            return a >= b;
        }
    }

    public static class DoubleNegation {
        @BeforeTemplate
        boolean before(boolean b) {
            return !!b;
        }

        @AfterTemplate
        boolean after(boolean b) {
            return b;
        }
    }

    public static class NegationInTernary {
        @BeforeTemplate
        boolean before(boolean a, boolean b) {
            return a ? !b : b;
        }

        @AfterTemplate
        boolean after(boolean a, boolean b) {
            return a != b;
        }
    }
}
