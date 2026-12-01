import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.models.ProductRelease

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.qodana")
    id("org.jetbrains.intellij.platform")
}

// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    testImplementation(libs.junit)

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        intellijIdea("2026.2.5.1")
        testFramework(TestFrameworkType.Platform)

        // Add plugin dependencies for compilation here, for example:
        // bundledPlugin("com.intellij.java")
    }
}

// No .form files are used; skip GUI instrumentation to avoid JDK-layout-dependent failures.
tasks.named("instrumentCode") { enabled = false }
tasks.named("instrumentTestCode") { enabled = false }

intellijPlatform {
    pluginConfiguration {
        version = project.version.toString()
        changeNotes = providers.fileContents(layout.projectDirectory.file("CHANGELOG.md")).asText.map { text ->
            text.substringAfter("## [Unreleased]").substringBefore("\n## [").trim()
        }
        ideaVersion {
            sinceBuild = "262"
        }
    }

    publishing {
        token = providers.environmentVariable("JETBRAINS_MARKETPLACE_TOKEN")
    }

    pluginVerification {
        ides {
            select {
                types = listOf(
                    IntelliJPlatformType.IntellijIdea,
                    IntelliJPlatformType.PyCharm,
                    IntelliJPlatformType.GoLand,
                    IntelliJPlatformType.Rider,
                    IntelliJPlatformType.CLion,
                    IntelliJPlatformType.WebStorm,
                    IntelliJPlatformType.PhpStorm,
                    IntelliJPlatformType.RubyMine,
                    IntelliJPlatformType.DataGrip,
                    IntelliJPlatformType.DataSpell,
                    IntelliJPlatformType.AndroidStudio,
                    IntelliJPlatformType.RustRover,
                )
                channels = listOf(ProductRelease.Channel.RELEASE)
                sinceBuild = "262"
                untilBuild = "262.*"
            }
        }
    }
}
