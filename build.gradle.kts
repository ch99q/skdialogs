import org.gradle.api.attributes.java.TargetJvmVersion

plugins {
    java
    id("com.modrinth.minotaur") version "2.9.0"
}

group = property("group") as String
version = property("version") as String

val paperVersion = property("paperVersion") as String
val skriptVersion = property("skriptVersion") as String

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.skriptlang.org/releases")
    maven("https://jitpack.io")
}

dependencies {
    // Compile-only: the server provides both at runtime.
    compileOnly("io.papermc.paper:paper-api:$paperVersion")
    compileOnly("com.github.SkriptLang:Skript:$skriptVersion")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Compile against APIs that the build JVM can read, including modern Paper on JDK 25.
// This does not change the Java 21 bytecode target of the plugin itself.
configurations.compileClasspath {
    attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, Runtime.version().feature())
}

// Release builds use the oldest supported APIs and run on Paper 1.21.x with Java 21.
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 21
}

tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    val tokens = mapOf("version" to version)
    inputs.properties(tokens)
    filesMatching("plugin.yml") {
        expand(tokens)
    }
}

modrinth {
    token.set(System.getenv("MODRINTH_TOKEN"))
    projectId.set("skdialogs")
    versionNumber.set(version as String)
    versionType.set("release")
    uploadFile.set(tasks.jar)
    // Minecraft target versions; run each Paper line on its supported JVM.
    gameVersions.addAll("1.21.8", "1.21.9", "1.21.10", "1.21.11", "26.1.1", "26.1.2", "26.2")
    loaders.addAll("paper", "purpur")
    dependencies {
        required.project("skript")
    }
    changelog.set(provider { changelogSection(version as String) })
    // The README, with relative links made absolute so they work off GitHub.
    syncBodyFrom.set(rootProject.file("README.md").readText()
            .replace(Regex("]\\((?!https?://|#)"), "](https://github.com/ch99q/skdialogs/blob/main/"))
}

/** This release's section of CHANGELOG.md, the same notes CI puts on the GitHub release. */
fun changelogSection(version: String): String {
    val lines = rootProject.file("CHANGELOG.md").readLines()
    val start = lines.indexOfFirst { it.startsWith("## [$version]") }
    require(start >= 0) { "CHANGELOG.md has no section for $version" }
    val rest = lines.drop(start + 1)
    val length = rest.indexOfFirst { it.startsWith("## [") }.let { if (it < 0) rest.size else it }
    return rest.take(length).joinToString("\n").trim()
}
