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
package org.openrewrite.java.template;

import com.google.testing.compile.JavaFileObjects;

import javax.tools.JavaFileObject;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Path;

final class Fixtures {
    static final Path INPUTS = Path.of("src/fixtures/java");
    static final Path EXPECTED = Path.of("src/expected/java");

    private Fixtures() {
    }

    static JavaFileObject fixture(String path) {
        return load(INPUTS.resolve(path));
    }

    static JavaFileObject expected(String path) {
        return load(EXPECTED.resolve(path));
    }

    private static JavaFileObject load(Path path) {
        try {
            return JavaFileObjects.forResource(path.toUri().toURL());
        } catch (MalformedURLException e) {
            throw new UncheckedIOException(e);
        }
    }
}
