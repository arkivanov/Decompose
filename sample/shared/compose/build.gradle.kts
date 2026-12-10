import com.arkivanov.gradle.bundle
import com.arkivanov.gradle.dependsOn
import com.arkivanov.gradle.iosCompat
import com.arkivanov.gradle.setupMultiplatform
import com.arkivanov.gradle.setupSourceSets
import org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl

plugins {
    id("kotlin-multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.arkivanov.gradle.setup")
}

setupMultiplatform {
    jvm()
    iosCompat(x64 = null)
    js { browser() }
}

kotlin {
    android {
        namespace = "com.arkivanov.sample.shared.compose"
    }

    export {
        @OptIn(ExperimentalSwiftExportDsl::class)
        swift {
            moduleName = "Shared" // Used by app-ios-compose
            rootPackage = "com.arkivanov.sample.shared"
            xcodeIntegration {
                configure(project(":sample:shared:shared")) {
                    moduleName = "SharedLogic"
                    rootPackage = "com.arkivanov.sample.shared"
                }
                configure(project(":decompose")) {
                    moduleName = "Decompose"
                    rootPackage = "com.arkivanov.decompose"
                }
                configure(deps.essenty.stateKeeper) {
                    moduleName = "EssentyStateKeeper"
                    rootPackage = "com.arkivanov.essenty.statekeeper"
                }
                configure(deps.androidx.lifecycle.lifecycleCommon) {
                    moduleName = "AndroidXLifecycleCommon"
                }
                configure(deps.androidx.lifecycle.lifecycleRuntime) {
                    moduleName = "AndroidXLifecycleRuntime"
                }
                configure(deps.androidx.navigationEvent.navigationEvent) {
                    moduleName = "AndroidXNavigationEvent"
                }
                configure(deps.jetbrains.kotlinx.kotlinxCoroutinesCore) {
                    moduleName = "KotlinxCoroutinesCore"
                }
            }
        }
    }

    setupSourceSets {
        val nonWeb by bundle()
        val jvm by bundle()
        val ios by bundle()
        val js by bundle()

        nonWeb dependsOn common
        (allSet - js) dependsOn nonWeb
        ios dependsOn common
        iosSet dependsOn ios

        common.main.dependencies {
            api(project(":decompose"))
            api(project(":sample:shared:shared"))
            api(deps.androidx.lifecycle.lifecycleCommon)
            api(deps.androidx.lifecycle.lifecycleRuntime)

            implementation(project(":extensions-compose"))
            implementation(deps.jetbrains.compose.runtime)
            implementation(deps.jetbrains.compose.foundation)
            implementation(deps.jetbrains.compose.material)
            implementation(deps.jetbrains.compose.ui)
            implementation(deps.jetbrains.compose.components.resources)
            implementation(deps.jetbrains.compose.material.materialIconsCore)
        }

        jvm.test.dependencies {
            implementation(deps.jetbrains.compose.ui.uiTestJunit4)
            implementation(deps.jetbrains.kotlinx.kotlinxCoroutinesSwing)
            implementation(deps.junit.junit)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Compose UI tests are jvmMain-only for now, so this check is not needed.
// Otherwise, remove it and add js.binaries.executable().
tasks.matching { it.name.startsWith("checkComposeUiTestConfiguration") }.configureEach {
    enabled = false
}

// Workaround for Swift Export bugs in generated sources.
// KT-89700: https://youtrack.jetbrains.com/issue/KT-89700
// KT-92149: https://youtrack.jetbrains.com/issue/KT-92149
val patchSwiftExportSources =
    tasks.register("patchSwiftExportSources") {
        outputs.upToDateWhen { false }
        doLast {
            layout.buildDirectory.dir("SPMPackage").get().asFile
                .walk()
                .filter { it.extension == "swift" }
                .forEach { file ->
                    val original = file.readText()
                    var patched = original
                    // KT-89700: subclass redeclares a final subscript from CreationExtras.
                    patched =
                        patched.replace(
                            Regex(
                                """(?s)\n[ \t]*/// Returns the value to which the specified \[key\] is associated, or null if this\n[ \t]*/// \[CreationExtras\] contains no mapping for the key\.\n[ \t]*public subscript\(\n[ \t]*key: any ExportedKotlinPackages\.androidx\.lifecycle\.viewmodel\.CreationExtras\.Key\n[ \t]*\) -> \(any KotlinRuntimeSupport\._KotlinBridgeable\)\? \{\n[ \t]*get \{\n[ \t]*_get\(key: key\)\n[ \t]*\}\n[ \t]*\}\n"""
                            ),
                            "\n",
                        )
                    // KT-92149: nested sealed classes named Child collide and emit removedDueToConflicts.
                    patched = patched.removeFunctionsReturning("removedDueToConflicts.Child_SealedType")
                    patched =
                        patched.replace(
                            "public typealias Child_SealedType = removedDueToConflicts.Child_SealedType",
                            "",
                        )
                    // KT-89700: subclass redeclares a final subscript from another module.
                    patched =
                        patched.replace(
                            Regex(
                                """(?s)\n[ \t]*/// Returns an instance of the child component corresponding to the provided \[configuration\],\n[ \t]*/// creating it if needed\.\n(?:[ \t]*///.*\n)*[ \t]*@_spi\([^\n]+\)\n[ \t]*public subscript\(\n[ \t]*configuration: any KotlinRuntimeSupport\._KotlinBridgeable\n[ \t]*\) -> any KotlinRuntimeSupport\._KotlinBridgeable \{\n[ \t]*get \{\n[ \t]*_get\(configuration: configuration\)\n[ \t]*\}\n[ \t]*\}\n"""
                            ),
                            "\n",
                        )
                    if (patched != original) {
                        file.writeText(patched)
                    }
                }
        }
    }

tasks.matching { it.name.endsWith("BuildSPMPackage") }.configureEach {
    dependsOn(patchSwiftExportSources)
}
tasks.matching { it.name.endsWith("GenerateSPMPackage") }.configureEach {
    finalizedBy(patchSwiftExportSources)
}

fun String.removeFunctionsReturning(returnType: String): String {
    val marker = "func sealedType() -> $returnType"
    val builder = StringBuilder()
    var index = 0
    while (true) {
        val markerIndex = indexOf(marker, index)
        if (markerIndex < 0) {
            builder.append(substring(index))
            return builder.toString()
        }

        var start = lastIndexOf('\n', markerIndex).let { if (it < 0) 0 else it + 1 }
        val previousLineStart = lastIndexOf('\n', start - 2).let { if (it < 0) 0 else it + 1 }
        if (substring(previousLineStart, start).contains("@_spi(")) {
            start = previousLineStart
        }

        val openBrace = indexOf('{', markerIndex)
        var depth = 0
        var end = openBrace
        while (end < length) {
            when (this[end]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) {
                        end++
                        break
                    }
                }
            }
            end++
        }
        if (end < length && this[end] == '\n') {
            end++
        }

        builder.append(substring(index, start))
        index = end
    }
}
