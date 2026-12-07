import io.papermc.hangarpublishplugin.model.Platforms
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.5.0"
    id("xyz.jpenilla.run-paper") version "3.1.0"
    id("com.gradleup.shadow") version "9.6.1"
    id("de.eldoria.plugin-yml.bukkit") version "0.9.0"
    id("io.papermc.hangar-publish-plugin") version "0.1.4"
}

group = "io.github.acopier"
version = "4.2"
val mcVersion = "1.21.4"

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$mcVersion-R0.1-SNAPSHOT")
    implementation("com.cjcrafter:foliascheduler:0.8.0")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
}

java {
  toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks {
    runServer {
        // Configure the Minecraft version for our task.
        // This is the only required configuration besides applying the plugin.
        // Your plugin's jar (or shadowJar if present) will be used automatically.
        minecraftVersion(mcVersion)
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

bukkit {
    name = "RailDest"
    description = "A plugin that allows fully automatic rail junctions."
    website = "https://github.com/acopier/raildest"
    author = "acopier"
    main = "io.github.acopier.raildest.RailDest"
    foliaSupported = true
    apiVersion = mcVersion
}

tasks.shadowJar {
    archiveFileName.set("RailDest-${version}.jar")
    relocate(
        "com.cjcrafter.foliascheduler",
        "io.github.acopier.raildest.schedulers"
    )
}

tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}

hangarPublish {
    publications.register("plugin") {
        version.set(project.version as String)
        channel.set("Release")
        id.set("RailDest")
        apiKey.set(System.getenv("HANGAR_API_TOKEN"))
        platforms {
            register(Platforms.PAPER) {
                jar.set(tasks.shadowJar.flatMap { it.archiveFile })
                val versions: List<String> = "$mcVersion.x"
                    .split(",")
                    .map { it.trim() }
                platformVersions.set(versions)
            }
        }
    }
}

tasks.build {
    dependsOn("shadowJar")
    dependsOn("jar")
}

tasks.compileJava {
    sourceCompatibility = "${JavaVersion.VERSION_21}"
    targetCompatibility = "${JavaVersion.VERSION_21}"
}

tasks.compileTestJava {
    sourceCompatibility = "${JavaVersion.VERSION_21}"
    targetCompatibility = "${JavaVersion.VERSION_21}"
}
