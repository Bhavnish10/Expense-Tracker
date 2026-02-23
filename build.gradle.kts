// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}

// Add repositories configuration for all projects
allprojects {
    repositories {
        google()
        mavenCentral()
        jcenter() // For backward compatibility with some libraries
    }
}