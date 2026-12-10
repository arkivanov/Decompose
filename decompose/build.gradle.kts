import com.arkivanov.gradle.bundle
import com.arkivanov.gradle.dependsOn
import com.arkivanov.gradle.plus
import com.arkivanov.gradle.setupBinaryCompatibilityValidator
import com.arkivanov.gradle.setupMultiplatform
import com.arkivanov.gradle.setupPublication
import com.arkivanov.gradle.setupSourceSets
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
    id("kotlin-multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("kotlinx-serialization")
    id("com.arkivanov.gradle.setup")
    id("com.dropbox.dependency-guard")

    id("io.github.tjokinen.android-bcv-bridge") // See the root build.gradle.kts
}

setupMultiplatform()
setupPublication()
setupBinaryCompatibilityValidator()

dependencyGuard {
    configuration("androidRuntimeClasspath")
}

kotlin {
    android {
        namespace = "com.arkivanov.decompose"
    }

    setupSourceSets {
        val android by bundle()
        val nonAndroid by bundle()
        val darwin by bundle()
        val itvos by bundle()
        val js by bundle()
        val wasmJs by bundle()
        val nonWeb by bundle()
        val web by bundle()
        val linux by bundle()

        darwin dependsOn common
        nonAndroid dependsOn common
        nonWeb dependsOn common
        (allSet - android) dependsOn nonAndroid
        (allSet - js - wasmJs) dependsOn nonWeb
        web dependsOn common
        (js + wasmJs) dependsOn web
        (iosSet + tvosSet) dependsOn itvos
        (darwinSet - iosSet - tvosSet + itvos) dependsOn darwin
        linux dependsOn common
        linuxSet dependsOn linux

        all {
            languageSettings {
                optIn("com.arkivanov.decompose.InternalDecomposeApi")
                optIn("com.arkivanov.decompose.ExperimentalDecomposeApi")
            }
        }

        common.main.dependencies {
            api(deps.essenty.lifecycle)
            api(deps.essenty.navigationEvent)
            api(deps.essenty.stateKeeper)
            api(deps.essenty.viewModel)
            api(deps.androidx.lifecycle.lifecycleCommon)
            api(deps.androidx.lifecycle.lifecycleRuntime)
            api(deps.androidx.lifecycle.lifecycleViewModel)
            api(deps.androidx.lifecycle.lifecycleViewModelSavedState)
            api(deps.androidx.savedState.savedState)
            api(deps.androidx.navigationEvent.navigationEvent)
            api(deps.jetbrains.kotlinx.kotlinxCoroutinesCore)
            api(deps.jetbrains.kotlinx.kotlinxSerializationCore)
        }

        common.test.dependencies {
            implementation(project(":decompose-test-utils"))
            implementation(deps.jetbrains.kotlinx.kotlinxCoroutinesCore)
            implementation(deps.jetbrains.kotlinx.kotlinxCoroutinesTest)
        }

        android.main.dependencies {
            implementation(deps.androidx.activity.activityKtx)
            implementation(deps.androidx.fragment.fragmentKtx)
        }

        android.test.dependencies {
            implementation(deps.robolectric.robolectric)
        }

        web.main.dependencies {
            implementation(deps.jetbrains.kotlinx.kotlinxSerializationJson)
        }

        wasmJs.main.dependencies {
            implementation(deps.jetbrains.kotlinx.kotlinxBrowser)
        }
    }
}

tasks.named<KotlinCompilationTask<*>>("compileKotlinWasmJs").configure {
    compilerOptions {
        freeCompilerArgs.add("-Xwasm-kclass-fqn")
    }
}
