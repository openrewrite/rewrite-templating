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

import org.jspecify.annotations.NullMarked;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Preconditions;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaParser;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.JavaVisitor;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.search.*;
import org.openrewrite.java.template.Primitive;
import org.openrewrite.java.template.function.*;
import org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor;
import org.openrewrite.java.tree.*;

import javax.annotation.Generated;
import java.util.*;

import static org.openrewrite.java.template.internal.AbstractRefasterJavaVisitor.EmbeddingOption.*;

/**
 * OpenRewrite recipe created for Refaster template {@code BooleanIdentity}.
 */
@SuppressWarnings("all")
@NullMarked
@Generated("org.openrewrite.java.template.processor.RefasterTemplateProcessor")
public class BooleanIdentityRecipe extends Recipe {

    private static final MethodMatcher BOOLEAN_LOGICAL_AND = new MethodMatcher("java.lang.Boolean logicalAnd(..)", true);
    private static final MethodMatcher BOOLEAN_LOGICAL_OR = new MethodMatcher("java.lang.Boolean logicalOr(..)", true);

    /**
     * Instantiates a new instance.
     */
    public BooleanIdentityRecipe() {}

    @Override
    public String getDisplayName() {
        //language=markdown
        return "Refaster template `BooleanIdentity`";
    }

    @Override
    public String getDescription() {
        //language=markdown
        return "Recipe created for the following Refaster template:\n```java\npublic class BooleanIdentity {\n    \n    @BeforeTemplate\n    boolean left(boolean value) {\n        return Boolean.logicalAnd(true, value);\n    }\n    \n    @BeforeTemplate\n    boolean right(boolean value) {\n        return Boolean.logicalAnd(value, true);\n    }\n    \n    @BeforeTemplate\n    boolean or(boolean value) {\n        return Boolean.logicalOr(false, value);\n    }\n    \n    @AfterTemplate\n    boolean after(boolean value) {\n        return value;\n    }\n}\n```\n.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        JavaVisitor<ExecutionContext> javaVisitor = new AbstractRefasterJavaVisitor() {
            JavaTemplate left;
            JavaTemplate right;
            JavaTemplate or;
            JavaTemplate after;

            @Override
            public J visitMethodInvocation(J.MethodInvocation elem, ExecutionContext ctx) {
                JavaTemplate.Matcher matcher;
                if (BOOLEAN_LOGICAL_AND.matches(elem) && hasArgumentCount(elem, 2) && hasLiteralArgument(elem, 0, true)) {
                    if (left == null) {
                        left = JavaTemplate.builder("Boolean.logicalAnd(true, #{value:any(boolean)})").build();
                    }
                    if ((matcher = left.matcher(getCursor())).find()) {
                        if (isStatementRequired()) {
                            return super.visitMethodInvocation(elem, ctx);
                        }
                        if (after == null) {
                            after = JavaTemplate.builder("#{value:any(boolean)}").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                        );
                    }
                }
                if (BOOLEAN_LOGICAL_OR.matches(elem) && hasArgumentCount(elem, 2) && hasLiteralArgument(elem, 0, false)) {
                    if (or == null) {
                        or = JavaTemplate.builder("Boolean.logicalOr(false, #{value:any(boolean)})").build();
                    }
                    if ((matcher = or.matcher(getCursor())).find()) {
                        if (isStatementRequired()) {
                            return super.visitMethodInvocation(elem, ctx);
                        }
                        if (after == null) {
                            after = JavaTemplate.builder("#{value:any(boolean)}").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                        );
                    }
                }
                if (BOOLEAN_LOGICAL_AND.matches(elem) && hasArgumentCount(elem, 2) && hasLiteralArgument(elem, 1, true)) {
                    if (right == null) {
                        right = JavaTemplate.builder("Boolean.logicalAnd(#{value:any(boolean)}, true)").build();
                    }
                    if ((matcher = right.matcher(getCursor())).find()) {
                        if (isStatementRequired()) {
                            return super.visitMethodInvocation(elem, ctx);
                        }
                        if (after == null) {
                            after = JavaTemplate.builder("#{value:any(boolean)}").build();
                        }
                        return embed(
                                after.apply(getCursor(), elem.getCoordinates().replace(), matcher.parameter(0)),
                                getCursor(),
                                ctx,
                                SHORTEN_NAMES, SIMPLIFY_BOOLEANS
                        );
                    }
                }
                return super.visitMethodInvocation(elem, ctx);
            }

        };
        return Preconditions.check(
                Preconditions.and(
                        Preconditions.not(new UsesType<>("com.google.errorprone.refaster.annotation.BeforeTemplate", true)),
                        Preconditions.not(new UsesType<>("org.openrewrite.java.template.Semantics", true)),
                        Preconditions.or(
                                new UsesMethod<>(BOOLEAN_LOGICAL_AND),
                                new UsesMethod<>(BOOLEAN_LOGICAL_OR)
                        )
                ),
                javaVisitor
        );
    }
}
