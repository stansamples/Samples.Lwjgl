repositories.mavenCentral()

plugins {
    kotlin("jvm")
}

tasks.register<JavaExec>("run") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.stansamples.lwjgl.AppKt"
}

dependencies {
    implementation("org.lwjgl:lwjgl:3.4.3")
}
