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
package org.openrewrite.java.template.processor;

import com.sun.tools.javac.code.Symbol;

import java.util.*;

/**
 * The {@code MethodMatcher} constants of one generated recipe, shared by its preconditions and its visitor.
 * <p>
 * Each matches any overload and any override, as the template matcher accepts calls that resolve to another overload
 * or to an override, as long as the arguments and receiver fit the template.
 */
class MethodMatcherConstants {
    private final Map<String, String> constantsByPattern = new HashMap<>();
    private final Map<String, String> patternsByConstant = new TreeMap<>();

    String constantFor(Symbol.MethodSymbol method) {
        String pattern = method.owner.getQualifiedName() + " " + method.name + "(..)";
        return constantsByPattern.computeIfAbsent(pattern, p -> {
            String constant = uniqueName(constantName(method));
            patternsByConstant.put(constant, p);
            return constant;
        });
    }

    boolean isEmpty() {
        return constantsByPattern.isEmpty();
    }

    String declarations() {
        StringBuilder declarations = new StringBuilder();
        patternsByConstant.forEach((name, pattern) ->
                declarations.append("    private static final MethodMatcher ").append(name)
                        .append(" = new MethodMatcher(\"").append(pattern).append("\", true);\n"));
        return declarations.append("\n").toString();
    }

    private static String constantName(Symbol.MethodSymbol method) {
        String owner = upperSnakeCase(method.owner.name.toString());
        return method.isConstructor() ? "NEW_" + owner : owner + "_" + upperSnakeCase(method.name.toString());
    }

    private static String upperSnakeCase(String identifier) {
        return identifier
                .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replaceAll("([A-Z])([A-Z][a-z])", "$1_$2")
                .replaceAll("[^A-Za-z0-9]+", "_")
                .toUpperCase(Locale.ROOT);
    }

    private String uniqueName(String base) {
        String name = base;
        for (int i = 2; patternsByConstant.containsKey(name); i++) {
            name = base + "_" + i;
        }
        return name;
    }
}
