import org.gradle.kotlin.dsl.kotlin

plugins {
    kotlin("jvm")
    kotlin("plugin.compose") version "2.1.0"
    id("org.jetbrains.compose") version "1.7.3"   // bump to latest if you like
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(project(":src:engine"))
    implementation(project(":src:shared"))
}

kotlin { jvmToolchain(17) }

compose.desktop {
    application { mainClass = "io.github.smiley4.strategygame.lab.MainKt" }
}
