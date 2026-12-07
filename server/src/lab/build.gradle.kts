import org.gradle.kotlin.dsl.kotlin

plugins {
    kotlin("jvm")
    kotlin("plugin.compose") version "2.2.21"
    id("org.jetbrains.compose") version "1.8.2"
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("io.github.compose-fluent:fluent:v0.1.0")
    implementation(project(":src:engine"))
    implementation(project(":src:shared"))
}

kotlin { jvmToolchain(17) }

compose.desktop {
    application { mainClass = "io.github.smiley4.strategygame.lab.MainKt" }
}
