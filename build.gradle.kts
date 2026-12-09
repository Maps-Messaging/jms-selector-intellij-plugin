plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "io.mapsmessaging.development.intellij"
version = "0.1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://repository.mapsmessaging.io/repository/maps_snapshots/") {
        mavenContent { snapshotsOnly() }
    }
    intellijPlatform { defaultRepositories() }
}
val platformVersion: String by project
val selectorVersion: String by project
java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }
dependencies {
    implementation("io.mapsmessaging:jms_selector_parser:$selectorVersion")
    intellijPlatform {
        intellijIdea(platformVersion)
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
    }
    testImplementation("junit:junit:4.13.2")
}
intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "253"
            untilBuild = "253.*"
        }
    }
}
tasks.processResources {
    from("LICENSE") { into("META-INF") }
}
