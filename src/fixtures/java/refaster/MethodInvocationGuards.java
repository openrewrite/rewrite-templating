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

import com.google.errorprone.refaster.Refaster;
import com.google.errorprone.refaster.annotation.AfterTemplate;
import com.google.errorprone.refaster.annotation.BeforeTemplate;

import java.util.Objects;
import java.util.regex.Pattern;

public class MethodInvocationGuards {

    public static class StringIsEmpty {
        @BeforeTemplate
        boolean before(String s) {
            return Refaster.anyOf(s.equals(""), "".equals(s));
        }

        @AfterTemplate
        boolean after(String s) {
            return s.isEmpty();
        }
    }

    public static class EqualsNull {
        @BeforeTemplate
        boolean before(Object o) {
            return Objects.equals(o, null);
        }

        @AfterTemplate
        boolean after(Object o) {
            return o == null;
        }
    }

    public static class IndexOfChar {
        @BeforeTemplate
        int before(String s) {
            return s.indexOf('"');
        }

        @AfterTemplate
        int after(String s) {
            return s.indexOf("\"");
        }
    }

    public static class SplitOnPipe {
        @BeforeTemplate
        String[] before(String s) {
            return s.split("\\|");
        }

        @AfterTemplate
        String[] after(String s) {
            return s.split(Pattern.quote("|"));
        }
    }

    public static class FormatSingleString {
        @BeforeTemplate
        String before(Object o) {
            return String.format("%s", o);
        }

        @AfterTemplate
        String after(Object o) {
            return String.valueOf(o);
        }
    }

    public static class EmptyStringBuilder {
        @BeforeTemplate
        StringBuilder before() {
            return new StringBuilder("");
        }

        @AfterTemplate
        StringBuilder after() {
            return new StringBuilder();
        }
    }
}
