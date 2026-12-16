pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
    plugins {
        id("com.android.application") version "9.2.1"
        kotlin("plugin.compose") version "2.3.21"
    }
}

rootProject.name = "LanglotDemo"

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        // Langlot is attached to the Langlot-Android releases. See the README for more info.
        exclusiveContent {
            forRepository {
                ivy("https://github.com/Kankoda/Langlot-Android/releases/download") {
                    patternLayout { artifact("[revision]/[artifact].[ext]") }
                    metadataSources { gradleMetadata() }
                }
            }
            filter { includeGroup("com.kankoda") }
        }
    }
}
