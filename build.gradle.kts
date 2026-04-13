// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    dependencies {
        classpath("com.squareup:javapoet:1.13.0")
    }
}
plugins {
    id("com.android.application") version "8.1.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
}
configurations.configureEach {
    resolutionStrategy {
        force("com.squareup:javapoet:1.13.0")
    }
}