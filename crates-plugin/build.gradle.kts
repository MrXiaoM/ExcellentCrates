import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("com.gradleup.shadow") version "9.2.2"
}

repositories {
    maven("https://nexus.phoenixdevt.fr/repository/maven-public/")
}

dependencies {
    compileOnly("net.Indyuce:MMOItems-API:6.10-SNAPSHOT")
    compileOnly("io.lumine:MythicLib-dist:1.6.2-SNAPSHOT")
    implementation(project(":crates-api"))
    implementation(project(":crates-core"))
    implementation(project(":integration-craftengine"))
    implementation(project(":integration-itemsadder"))
    implementation(project(":integration-nexo"))
    implementation(project(":integration-packetevents"))
    implementation(project(":integration-papi"))
}

tasks.named<Jar>("jar") {
    archiveClassifier.set("thin") 
}

// Configure the shadowJar task to bundle the necessary dependencies.
tasks.named<ShadowJar>("shadowJar") {
    archiveBaseName.set("ExcellentCrates")
    archiveVersion.set(project.version.toString())
    archiveClassifier.set("")
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    processResources {
        val currentVersion = project.version.toString()
        inputs.property("version", currentVersion)
        filesMatching(listOf("plugin.yml", "paper-plugin.yml")) {
            expand(mapOf("version" to currentVersion))
        }
    }
}

// Equivalent of the maven-source-plugin.
//java {
//    withSourcesJar()
//    withJavadocJar()
//}

// Ensure that building the project runs the shadowJar task.
tasks.named("build") {
    dependsOn(tasks.named("shadowJar"))
}