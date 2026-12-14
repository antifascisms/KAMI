@file:Suppress("PropertyName")

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val minecraft_version: String by project
val mod_version: String by project
val maven_group: String by project

plugins {
    id("net.fabricmc.fabric-loom")
    id("maven-publish")
    kotlin("jvm")
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

version = "$minecraft_version-$mod_version"
group = maven_group

repositories {
    mavenCentral()
    maven("https://jitpack.io") {
        name = "jitpack.io"
        content { includeGroupByRegex("com\\.github\\..*") }
    }
    maven("https://maven.meteordev.org/snapshots") {
        name = "meteor-snapshots"
        content { includeGroup("meteordevelopment") }
    }
}

dependencies {
    val loader_version: String by project
    val fabric_api_version: String by project
    val kotlin_version: String by project
    val fiber_version: String by project
    val imgui_version: String by project
    val reflections_version: String by project
    val alpine_version: String by project
    val fuzzywuzzy_version: String by project
    val baritone_version: String by project

    /** Compile against [notation] and nest it inside the mod jar (jar-in-jar). */
    fun bundle(notation: String, action: ExternalModuleDependency.() -> Unit = {}) {
        implementation(notation, action)
        include(notation, action)
    }

    // Fabric setup (26.x is unobfuscated: no mappings needed)
    minecraft("com.mojang:minecraft:$minecraft_version")
    implementation("net.fabricmc:fabric-loader:$loader_version")

    // Baritone is optional at runtime; KAMI only integrates with it when present.
    compileOnly("meteordevelopment:baritone:$baritone_version") { isTransitive = false }

    bundle("com.github.fablabsmc:fiber:$fiber_version")
    bundle("org.jetbrains.kotlin:kotlin-stdlib:$kotlin_version")
    bundle("org.jetbrains.kotlin:kotlin-reflect:$kotlin_version")

    bundle("org.reflections:reflections:$reflections_version")
    bundle("org.javassist:javassist:3.30.2-GA")
    bundle("com.github.ZeroMemes:Alpine:$alpine_version")
    bundle("net.jodah:typetools:0.6.3")
    bundle("me.xdrop:fuzzywuzzy:$fuzzywuzzy_version")

    // imgui
    bundle("io.github.spair:imgui-java-binding:$imgui_version")
    bundle("io.github.spair:imgui-java-lwjgl3:$imgui_version") { isTransitive = false }
    listOf("linux", "macos", "windows").forEach {
        bundle("io.github.spair:imgui-java-natives-$it:$imgui_version")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_25)
        optIn.add("kotlin.io.path.ExperimentalPathApi")
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(25)
        options.compilerArgs.addAll(listOf("-Xmaxerrs", "2000"))
    }

    processResources {
        val version = project.version
        inputs.property("version", version)
        filesMatching("fabric.mod.json") {
            expand("version" to version)
        }
    }
}

// `./gradlew runClient -PmixinAudit` applies every mixin at startup and logs each failed injection.
if (project.hasProperty("mixinAudit")) {
    loom.runs.named("client") {
        vmArgs("-Dkami.mixinAudit=true", "-Dmixin.ignoreRequired=true", "-Dmixin.debug.countInjections=true")
    }
}

// Run the game on a release (Temurin) JDK 25. An early-access JDK 25 build (e.g. "25-loom") lacks APIs
// Minecraft 26.3 calls, such as Math.powExact, and crashes at startup.
tasks.withType<net.fabricmc.loom.task.RunGameTask>().configureEach {
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
        vendor.set(JvmVendorSpec.ADOPTIUM)
    })
}
