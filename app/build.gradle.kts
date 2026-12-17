import org.gradle.nativeplatform.platform.internal.DefaultNativePlatform

repositories.mavenCentral()

plugins {
    kotlin("jvm")
}

val platform = providers.gradleProperty("platform").get()
val arch = providers.gradleProperty("arch").get()

tasks.register<JavaExec>("run") {
    val platform = platform
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.stansamples.lwjgl.AppKt"
    doFirst {
        val os = DefaultNativePlatform.getCurrentOperatingSystem()
        when (platform) {
            "macos" -> {
                if (!os.isMacOsX) TODO()
                jvmArgs = listOf("-XstartOnFirstThread")
            }
            else -> TODO()
        }
    }
}

dependencies {
    implementation("org.lwjgl:lwjgl:3.4.3")
    implementation("org.lwjgl:lwjgl-glfw:3.4.3")
    implementation("org.lwjgl:lwjgl-opengl:3.4.3")
    implementation("org.lwjgl:lwjgl-freetype:3.4.3")
    val classifier = when ("${platform}-${arch}") {
        "macos-arm64" -> "natives-macos-arm64"
        else -> TODO()
    }
    runtimeOnly("org.lwjgl:lwjgl:3.4.3:$classifier")
    runtimeOnly("org.lwjgl:lwjgl-glfw:3.4.3:$classifier")
    runtimeOnly("org.lwjgl:lwjgl-opengl:3.4.3:$classifier")
    runtimeOnly("org.lwjgl:lwjgl-freetype:3.4.3:$classifier")
}
