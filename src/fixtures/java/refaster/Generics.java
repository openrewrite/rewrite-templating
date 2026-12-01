/*
 * Copyright 2024 the original author or authors.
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
import org.assertj.core.api.AbstractBooleanAssert;
import org.assertj.core.api.ObjectAssert;
import org.jspecify.annotations.Nullable;
import org.openrewrite.java.template.RecipeDescriptor;

import java.util.*;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

public class Generics {

    public static class FirstElement {
        @BeforeTemplate
        String before(List<String> l) {
            return l.iterator().next();
        }

        @AfterTemplate
        String after(List<String> l) {
            return l.get(0);
        }
    }

    public static class EmptyCollections<K, T> {
        @BeforeTemplate
        List<T> emptyList() {
            return Collections.emptyList();
        }

        @BeforeTemplate
        Collection<T> emptyMap() {
            return Collections.<K, T>emptyMap().values();
        }

        @BeforeTemplate
        List<T> newList() {
            return new ArrayList<>();
        }

        @BeforeTemplate
        Map<K, T> newMap() {
            return new HashMap<>();
        }
    }

    public static class Wilcards<T> {

        @BeforeTemplate
        Comparator<?> wilcard1(Comparator<?> cmp) {
            return cmp.thenComparingInt(null);
        }

        @BeforeTemplate
        Comparator<? extends Number> wilcard2(Comparator<? extends Number> cmp) {
            return cmp.thenComparingInt(null);
        }

        @BeforeTemplate
        Comparator<T> wilcard3(Comparator<T> cmp) {
            return cmp.thenComparingInt(null);
        }

        @BeforeTemplate
        Comparator<? extends T> wilcard4(Comparator<? extends T> cmp) {
            return cmp.thenComparingInt(null);
        }
    }

    @RecipeDescriptor(name = "Generics.Annotated", description = "Generics with annotations.")
    public static class Annotated<T extends @Nullable Number> {
        @BeforeTemplate
        boolean before(List<? extends @Nullable Void> a, List<? extends @Nullable T> b) {
            return a.equals(b);
        }
    }

    public static class LambdaReferences<T> {

        @BeforeTemplate
        Function<T, String> lambda() {
            return e -> e.toString();
        }

        @BeforeTemplate
        Function<T, String> reference() {
            return T::toString;
        }
    }

    public static class SameTypeVariable<T> {
        @BeforeTemplate
        AbstractBooleanAssert<?> before(T actual, T expected) {
            return Refaster.anyOf(
                    assertThat(actual == expected).isTrue(),
                    assertThat(actual != expected).isFalse());
        }

        @AfterTemplate
        ObjectAssert<T> after(T actual, T expected) {
            return assertThat(actual).isSameAs(expected);
        }
    }

    public static class EqualsTypeVariable<T> {
        @BeforeTemplate
        boolean before(T actual, T expected) {
            return Objects.equals(actual, expected);
        }
    }

    public static class ChainedReferenceComparison<T> {
        @BeforeTemplate
        boolean before(T a, T b, T c, T d) {
            return a == b && b != c && d.equals(a);
        }
    }
}
