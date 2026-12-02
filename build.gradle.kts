import org.jetbrains.changelog.Changelog
import org.jetbrains.changelog.markdownToHTML
import org.jetbrains.changelog.date
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

fun properties(key: String) = providers.gradleProperty(key)
fun environment(key: String) = providers.environmentVariable(key)
fun listProperty(key: String) = properties(key).map { it.split(',').map(String::trim).filter(String::isNotEmpty) }

plugins {
    id("java") // Java support
    alias(libs.plugins.kotlin) // Kotlin support
    alias(libs.plugins.intelliJPlatform) // IntelliJ Platform Gradle Plugin
    alias(libs.plugins.changelog) // Gradle Changelog Plugin
    alias(libs.plugins.qodana) // Gradle Qodana Plugin
    alias(libs.plugins.kover) // Gradle Kover Plugin
    id("org.jetbrains.kotlin.plugin.serialization") version (libs.versions.kotlin) // Kotlin Serialization Plugin
}

group = properties("pluginGroup").get()
version = properties("pluginVersion").get()

// Set the JVM language level used to build the project.
kotlin {
    jvmToolchain(17)
}

// Configure project's dependencies
repositories {
    mavenCentral()

    // IntelliJ Platform Gradle Plugin Repositories Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-repositories-extension.html
    intellijPlatform {
        defaultRepositories()
    }
}

// Dependencies are managed with Gradle version catalog - read more: https://docs.gradle.org/current/userguide/platforms.html#sub:version-catalog
dependencies {
//    implementation(libs.annotations)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    testImplementation(libs.junit)

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        create(properties("platformType"), properties("platformVersion"))

        // Plugin Dependencies. Uses `platformBundledPlugins` property from the gradle.properties file for bundled IntelliJ Platform plugins.
        bundledPlugins(listProperty("platformBundledPlugins"))

        // Plugin Dependencies. Uses `platformPlugins` property from the gradle.properties file for plugin from JetBrains Marketplace.
        plugins(listProperty("platformPlugins"))

        pluginVerifier()
        zipSigner()
        testFramework(TestFrameworkType.Platform)
    }
}

// Configure IntelliJ Platform Gradle Plugin - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-extension.html
intellijPlatform {
    pluginConfiguration {
        name = properties("pluginName")
        version = properties("pluginVersion")

        // Extract the <!-- Plugin description --> section from README.md and provide for the plugin's manifest
        description = providers.fileContents(layout.projectDirectory.file("README.md")).asText.map {
            val start = "<!-- Plugin description -->"
            val end = "<!-- Plugin description end -->"

            with(it.lines()) {
                if (!containsAll(listOf(start, end))) {
                    throw GradleException("Plugin description section not found in README.md:\n$start ... $end")
                }
                subList(indexOf(start) + 1, indexOf(end)).joinToString("\n").let(::markdownToHTML)
            }
        }

        val changelog = project.changelog // local variable for configuration cache compatibility

        // What users see as the plugin's "What's New" text: these changelog sections, plus the dependency updates of
        // the Build section. The generated changelog also has sections for tests, builds, refactorings and merge
        // commits, which say nothing to them. The release notes on GitHub keep the same parts, see
        // .github/scripts/release-notes.awk. Local variables for configuration cache compatibility.
        val userFacingSections = setOf("Feature", "Bug Fixes", "Performance")
        // How Dependabot starts its commit subjects; the project's own commits are written in lower case.
        val dependencyUpdatePrefix = "Bump "

        // Get the latest available change notes from the changelog file
        changeNotes = properties("pluginVersion").map { pluginVersion ->
            with(changelog) {
                val item = getOrNull(pluginVersion) ?: getUnreleased()
                val dependencies = item.sections["Build"].orEmpty()
                    .filter { it.removePrefix("- ").startsWith(dependencyUpdatePrefix) }
                    .toSet()
                val sections = item.sections.filterKeys { it in userFacingSections } +
                    if (dependencies.isEmpty()) emptyMap() else mapOf("Dependencies" to dependencies)
                renderItem(
                    item
                        .copy(item.version, item.header, item.summary, item.isUnreleased, sections)
                        .withHeader(false)
                        .withEmptySections(false),
                    Changelog.OutputType.HTML,
                )
            }
        }

        ideaVersion {
            sinceBuild = properties("pluginSinceBuild")
        }
    }

    signing {
        certificateChain = environment("CERTIFICATE_CHAIN")
        privateKey = environment("PRIVATE_KEY")
        password = environment("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = environment("PUBLISH_TOKEN")
        // The pluginVersion is based on the SemVer (https://semver.org) and supports pre-release labels, like 2.1.7-alpha.3
        // Specify pre-release label to publish the plugin in a custom Release Channel automatically. Read more:
        // https://plugins.jetbrains.com/docs/intellij/deployment.html#specifying-a-release-channel
        channels = properties("pluginVersion").map {
            listOf(
                it.substringAfter('-', "").substringBefore('.').ifEmpty { "default" })
        }
    }

    pluginVerification {
        ides {
            // Every recommended IDE means downloading about ten of them, which takes most of the time of the check.
            // Pull requests are verified against the oldest supported IDE, which the plugin is built with, and the
            // newest one; the build of the main branch passes -PverifyAllIdes to verify against all of them.
            if (providers.gradleProperty("verifyAllIdes").isPresent) {
                recommended()
            } else {
                current()
                latest { }
            }
        }
    }
}

// Configure Gradle Changelog Plugin - read more: https://github.com/JetBrains/gradle-changelog-plugin
changelog {
    groups.empty()
    repositoryUrl = properties("pluginRepositoryUrl")
    header.set(provider { "[${version.get()}] - ${date()}" })
    headerParserRegex.set($$"""^v?((0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)(?:-((?:0|[1-9]\d*|\d*[a-zA-Z-][0-9a-zA-Z-]*)(?:\.(?:0|[1-9]\d*|\d*[a-zA-Z-][0-9a-zA-Z-]*))*))?(?:\+([0-9a-zA-Z-]+(?:\.[0-9a-zA-Z-]+)*))?)$""".toRegex())
}

// Configure Gradle Kover Plugin - read more: https://github.com/Kotlin/kotlinx-kover#configuration
kover {
    currentProject {
        // The `testUi` source set and task are registered by the IntelliJ Platform Gradle Plugin for Starter UI tests,
        // which this project does not have: keep them out of the coverage report and of the `check` task graph.
        sources {
            excludedSourceSets.add("testUi")
        }
        instrumentation {
            disabledForTestTasks.add("testUi")
        }
    }
    reports {
        total {
            xml {
                onCheck = true
            }
        }
    }
}

tasks {
    wrapper {
        gradleVersion = properties("gradleVersion").get()
    }

    publishPlugin {
        dependsOn(patchChangelog)
    }

    test {
        // Folder of an installed @webos-tools/cli; when set, the tests that need the real CLI run instead of being
        // skipped. Declared as an input so a cached or up-to-date result is not reused when it changes.
        val webosCliDir = providers.environmentVariable("WEBOS_CLI_DIR")
        inputs.property("webosCliDir", webosCliDir.orElse(""))
        webosCliDir.orNull?.let { environment("WEBOS_CLI_DIR", it) }
    }
}

// Configure UI tests plugin
// Read more: https://github.com/JetBrains/intellij-ui-test-robot
intellijPlatformTesting {
    runIde {
        register("runIdeForUiTests") {
            task {
                jvmArgumentProviders += CommandLineArgumentProvider {
                    listOf(
                        "-Drobot-server.port=8082",
                        "-Dide.mac.message.dialogs.as.sheets=false",
                        "-Djb.privacy.policy.text=<!--999.999-->",
                        "-Djb.consents.confirmation.enabled=false",
                    )
                }
            }

            plugins {
                robotServerPlugin()
            }
        }

        // Runs the plugin in an IDE installed on this machine, with the UI test robot server enabled:
        // ./gradlew runLocalIde -PlocalIdePath=/path/to/IDE [-PlocalIdeProject=/path/to/project]
        providers.gradleProperty("localIdePath").orNull?.let { idePath ->
            register("runLocalIde") {
                localPath = file(idePath)
                task {
                    providers.gradleProperty("localIdeProject").orNull?.let { args(it) }
                    jvmArgumentProviders += CommandLineArgumentProvider {
                        listOf(
                            "-Drobot-server.port=8082",
                            "-Dide.mac.message.dialogs.as.sheets=false",
                            "-Didea.trust.all.projects=true",
                            "-Dide.show.tips.on.startup.default.value=false",
                        )
                    }
                }
                plugins {
                    robotServerPlugin()
                }
            }
        }
    }
}
