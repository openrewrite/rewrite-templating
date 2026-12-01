import nebula.plugin.contacts.Contact
import nebula.plugin.contacts.ContactsExtension
import nebula.plugin.release.NetflixOssStrategies.SNAPSHOT
import nebula.plugin.release.git.base.ReleasePluginExtension
import nl.javadude.gradle.plugins.license.LicenseExtension
import java.util.*

plugins {
    `java-library`
    signing

    id("com.netflix.nebula.maven-resolved-dependencies") version "latest.release"
    id("com.netflix.nebula.release") version "latest.release"

    id("com.github.hierynomus.license") version "0.16.1"
    id("com.github.jk1.dependency-license-report") version "1.16"
    id("org.owasp.dependencycheck") version "latest.release"

    id("com.netflix.nebula.maven-publish") version "latest.release"
    id("com.netflix.nebula.contacts") version "latest.release"
    id("com.netflix.nebula.info") version "latest.release"

    id("com.netflix.nebula.javadoc-jar") version "latest.release"
    id("com.netflix.nebula.source-jar") version "latest.release"
    id("com.netflix.nebula.maven-apache-license") version "latest.release"
}

group = "org.openrewrite"
description = "Auto-templating for rewrite-java."

apply(plugin = "com.netflix.nebula.publish-verification")

configure<ReleasePluginExtension> {
    defaultVersionStrategy = SNAPSHOT(project)
}

dependencyCheck {
    analyzers.assemblyEnabled = false
    failBuildOnCVSS = System.getenv("FAIL_BUILD_ON_CVSS")?.toFloatOrNull() ?: 9.0F
    format = System.getenv("DEPENDENCY_CHECK_FORMAT") ?: "HTML"
    nvd.apiKey = System.getenv("NVD_API_KEY")
    analyzers.centralEnabled = System.getenv("CENTRAL_ANALYZER_ENABLED").toBoolean()
    analyzers.ossIndex.username = System.getenv("OSSINDEX_USERNAME")
    analyzers.ossIndex.password = System.getenv("OSSINDEX_PASSWORD")

}
val codegenomeUsername = providers.gradleProperty("codegenomeUsername").orNull
val codegenomePassword = providers.gradleProperty("codegenomePassword").orNull
val codegenomeConfigured = !codegenomeUsername.isNullOrBlank() && !codegenomePassword.isNullOrBlank()

repositories {
    mavenLocal()
    if (codegenomeConfigured) {
        // The Code Genome Project is the only publish target for both snapshots and releases;
        // group-scoped to the artifacts it serves.
        maven {
            name = "codegenome"
            url = uri("https://artifacts.codegenomeproject.org/maven")
            credentials {
                username = codegenomeUsername
                password = codegenomePassword
            }
            content {
                includeGroupAndSubgroups("org.openrewrite")
                includeGroupAndSubgroups("io.moderne")
                includeVersionByRegex(".*", ".*", ".*-backpatch-.*")
            }
        }
    }
    mavenCentral {
        content {
            if (codegenomeConfigured) {
                // Central no longer receives these groups, so leaving it as a fallback would
                // silently serve stale releases rather than fail loudly.
                excludeGroupAndSubgroups("org.openrewrite")
                excludeGroupAndSubgroups("io.moderne")
            }
        }
    }
}

configurations.all {
    resolutionStrategy {
        cacheChangingModulesFor(0, TimeUnit.SECONDS)
        cacheDynamicVersionsFor(0, TimeUnit.SECONDS)
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(8))
    }
}

val compiler = javaToolchains.compilerFor {
    languageVersion.set(JavaLanguageVersion.of(8))
}
val tools = compiler.get().metadata.installationPath.file("lib/tools.jar")

dependencies {
    compileOnly(files(tools))
    compileOnly("org.jetbrains:annotations:24.0.+")

    compileOnly("org.projectlombok:lombok:latest.release")
    annotationProcessor("org.projectlombok:lombok:latest.release")
    compileOnly("org.openrewrite:rewrite-java:latest.release")
    implementation("org.jspecify:jspecify:latest.release")

    // Needed for Error Prone annotations like @BeforeTemplate
    testImplementation("com.google.errorprone:error_prone_core:latest.release") {
        exclude("com.google.auto.service", "auto-service-annotations")
    }

    // Needed for annotation processing tests
    testImplementation(files(tools))
    testImplementation("org.openrewrite:rewrite-java:latest.integration")
    testImplementation("org.openrewrite:rewrite-test:latest.integration")
    testRuntimeOnly("org.openrewrite:rewrite-java-25:latest.integration")
    // Skip `2.1.0-alpha0` for now over "class file has wrong version 55.0, should be 52.0"
    testImplementation("org.slf4j:slf4j-api:2.0.+")
    testImplementation("com.google.testing.compile:compile-testing:latest.release")
    testImplementation("jakarta.annotation:jakarta.annotation-api:2.+")
    testImplementation("javax.annotation:javax.annotation-api:1.+")

    testImplementation("org.assertj:assertj-core:3.27.6")
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.13.3")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.13.3")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.13.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Configure main source compilation for Java 8
tasks.named<JavaCompile>("compileJava") {
    sourceCompatibility = JavaVersion.VERSION_1_8.toString()
    targetCompatibility = JavaVersion.VERSION_1_8.toString()
}

// Configure test source compilation for Java 25
tasks.named<JavaCompile>("compileTestJava") {
    sourceCompatibility = JavaVersion.VERSION_25.toString()
    targetCompatibility = JavaVersion.VERSION_25.toString()

    options.compilerArgs.addAll(
        listOf(
            "--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED"
        )
    )
}

// Annotation processor inputs, and the outputs the processor tests expect from them, which these tests read from disk.
// Both are compiled as-is, without the processor. The expected recipes get only what a recipe module ships at runtime,
// so the tests running them catch generated code that relies on the Refaster rules or their dependencies.
val matchers = sourceSets.create("matchers")
val fixtures = sourceSets.create("fixtures") {
    compileClasspath += sourceSets.test.get().output + sourceSets.test.get().compileClasspath
}
val expected = sourceSets.create("expected")
val expectedTest = sourceSets.create("expectedTest")

configurations {
    "matchersImplementation" { extendsFrom(implementation.get()) }
    "expectedImplementation" { extendsFrom(getByName("matchersImplementation")) }
    "expectedTestImplementation" { extendsFrom(getByName("expectedImplementation")) }
    "expectedTestRuntimeOnly" { extendsFrom(testRuntimeOnly.get()) }
}

dependencies {
    "matchersImplementation"(sourceSets.main.get().output)
    "matchersImplementation"("org.openrewrite:rewrite-java:latest.integration")
    testImplementation(matchers.output)

    "expectedImplementation"(matchers.output)
    "expectedCompileOnly"("javax.annotation:javax.annotation-api:1.+")

    "expectedTestImplementation"(expected.output)
    "expectedTestImplementation"("org.openrewrite:rewrite-test:latest.integration")
    "expectedTestImplementation"("org.junit.jupiter:junit-jupiter-api:5.13.3")
}

val java25Compiler = javaToolchains.compilerFor {
    languageVersion.set(JavaLanguageVersion.of(25))
}
sourceSets.matching { it.name != SourceSet.MAIN_SOURCE_SET_NAME }.configureEach {
    tasks.named<JavaCompile>(compileJavaTaskName) {
        javaCompiler.set(java25Compiler)
    }
}

tasks.test {
    inputs.files(fixtures.java, expected.java)
        .withPropertyName("fixtures")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

val runExpectedTests = tasks.register<Test>("expectedTest") {
    description = "Runs the expected recipes in src/expected/java against sample sources."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = expectedTest.output.classesDirs
    classpath = expectedTest.runtimeClasspath
}

tasks.check {
    dependsOn(fixtures.classesTaskName, runExpectedTests)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
    })
    jvmArgs(
        "--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED"
    )
}

tasks.withType<Javadoc>().configureEach {
    // assertTrue(boolean condition) -> assertThat(condition).isTrue()
    // warning - invalid usage of tag >
    // see also: https://blog.joda.org/2014/02/turning-off-doclint-in-jdk-8-javadoc.html
    (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:none", "-quiet")
}

configure<ContactsExtension> {
    val team = Contact("team@moderne.io")
    team.moniker("Team Moderne")
    people["team@moderne.io"] = team
}

configure<LicenseExtension> {
    ext.set("year", Calendar.getInstance().get(Calendar.YEAR))
    skipExistingHeaders = true
    header = project.rootProject.file("gradle/licenseHeader.txt")
    mapping(kotlin.collections.mapOf("kt" to "SLASHSTAR_STYLE", "java" to "SLASHSTAR_STYLE"))
    strictCheck = true
    exclude("recipes/")
}

// configure license information in MANIFEST.MF to enable documentation generation
tasks.jar {
    manifest {
        attributes(
            "License-Name" to "Apache License Version 2.0",
            "License-Url" to "https://www.apache.org/licenses/LICENSE-2.0"
        )
    }
}

configure<PublishingExtension> {
    // Inert unless AWS credentials are present, so only CI publishes to the Code Genome Project.
    val awsAccessKey = System.getenv("AWS_ACCESS_KEY_ID")
    if (!awsAccessKey.isNullOrEmpty()) {
        repositories {
            maven {
                name = "cgp"
                // Region-qualified host, else Gradle's S3 transport defaults to us-east-1 (the bucket is us-west-2).
                url = uri("s3://codegenome-artifacts.s3.us-west-2.amazonaws.com/maven")
                credentials(AwsCredentials::class) {
                    accessKey = awsAccessKey
                    secretKey = System.getenv("AWS_SECRET_ACCESS_KEY")
                    System.getenv("AWS_SESSION_TOKEN")?.takeIf { it.isNotEmpty() }?.let { sessionToken = it }
                }
            }
        }
    }

    publications {
        named("nebula", MavenPublication::class.java) {
            suppressPomMetadataWarningsFor("runtimeElements")

            pom.withXml {
                (asElement().getElementsByTagName("dependencies")
                    .item(0) as org.w3c.dom.Element?)?.let { dependencies ->
                    dependencies.getElementsByTagName("dependency").let { dependencyList ->
                        var i = 0
                        var length = dependencyList.length
                        while (i < length) {
                            (dependencyList.item(i) as org.w3c.dom.Element).let { dependency ->
                                if ((dependency.getElementsByTagName("scope")
                                        .item(0) as org.w3c.dom.Element).textContent == "provided"
                                ) {
                                    dependencies.removeChild(dependency)
                                    i--
                                    length--
                                }
                            }
                            i++
                        }
                    }
                }
            }
        }
    }
}

val signingKey: String? by project
val signingPassword: String? by project
// Releases go to the Code Genome Project, which needs no signature: a build signs when it is given the key, and
// requires a signature only when asked to.
val requireSigning = project.hasProperty("forceSigning")
if (signingKey != null && signingPassword != null) {
    signing {
        isRequired = requireSigning
        useInMemoryPgpKeys(signingKey, signingPassword)
        sign(publishing.publications["nebula"])
    }
} else if (requireSigning) {
    throw RuntimeException("Artifact signing is required, but signingKey and/or signingPassword are null")
}
