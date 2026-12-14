import org.gradle.nativeplatform.platform.internal.DefaultNativePlatform

repositories.mavenCentral()

plugins {
    kotlin("jvm")
}

tasks.register<JavaExec>("run") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.stansamples.lwjgl.AppKt"
    doFirst {
        val os = DefaultNativePlatform.getCurrentOperatingSystem()
        when {
            os.isMacOsX -> {
                jvmArgs = listOf("-XstartOnFirstThread")
            }
        }
    }
}

dependencies {
    implementation("org.lwjgl:lwjgl:3.4.3")
    implementation("org.lwjgl:lwjgl-glfw:3.4.3")
    implementation("org.lwjgl:lwjgl-opengl:3.4.3")
    runtimeOnly("org.lwjgl:lwjgl:3.4.3:natives-macos-arm64")
    runtimeOnly("org.lwjgl:lwjgl-glfw:3.4.3:natives-macos-arm64")
    runtimeOnly("org.lwjgl:lwjgl-opengl:3.4.3:natives-macos-arm64")
}
