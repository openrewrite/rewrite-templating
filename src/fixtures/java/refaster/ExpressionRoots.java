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

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class ExpressionRoots {

    public static class ObjectsToStringReference {
        @BeforeTemplate
        Function<Object, String> before() {
            return Objects::toString;
        }

        @AfterTemplate
        Function<Object, String> after() {
            return String::valueOf;
        }
    }

    public static class ToArrayElement {
        @BeforeTemplate
        Object before(List<?> list, int i) {
            return list.toArray()[i];
        }

        @AfterTemplate
        Object after(List<?> list, int i) {
            return list.get(i);
        }
    }

    public static class RedundantIntCast {
        @BeforeTemplate
        int before(int i) {
            return (int) Math.abs(i);
        }

        @AfterTemplate
        int after(int i) {
            return Math.abs(i);
        }
    }

    public static class InstanceOfString {
        @BeforeTemplate
        boolean before(Object o) {
            return o instanceof String;
        }

        @AfterTemplate
        boolean after(Object o) {
            return String.class.isInstance(o);
        }
    }

    public static class EmptyStringArray {
        @BeforeTemplate
        String[] before() {
            return new String[]{};
        }

        @AfterTemplate
        String[] after() {
            return new String[0];
        }
    }
}
