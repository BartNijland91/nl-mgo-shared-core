import java.nio.file.Files
import java.nio.file.StandardCopyOption
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.kmp.library)
    `maven-publish`
}

group = "nl.rijksoverheid.mgo"
version = "0.1.0"

val distDir = rootProject.layout.projectDirectory.dir("dist")

kotlin {
    android {
        namespace = "nl.rijksoverheid.mgo.sharedcore"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget.set(JvmTarget.JVM_21) }
        withHostTest {}
    }

    val xcframework = XCFramework("SharedCore")
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "SharedCore"
            isStatic = true
            binaryOption("bundleId", "nl.rijksoverheid.mgo.sharedcore")
            xcframework.add(this)
        }
    }

    js {
        outputModuleName = "mgo-shared-core"
        useEsModules()
        browser()
        binaries.library()
        generateTypeScriptDefinitions()
        compilations["main"].packageJson {
            name = "@minvws/mgo-shared-core"
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        androidMain.dependencies { implementation(libs.ktor.client.okhttp) }
        iosMain.dependencies { implementation(libs.ktor.client.darwin) }
        jsMain.dependencies {
            implementation(libs.ktor.client.js)
            // Ktor requests ws 8.20.1, which has known vulnerabilities (GHSA-96hv-2xvq-fx4p, GHSA-37g9-w4hg-h9qr).
            implementation(npm("ws", "8.23.4"))
        }
    }
}

publishing {
    repositories {
        maven {
            name = "dist"
            url = uri(distDir.dir("android"))
        }
    }
}

// --- Packages: each task fills its own directory in dist/ ---

val cleanAndroidDist = tasks.register<Delete>("cleanAndroidDist") {
    delete(distDir.dir("android"))
}

tasks.withType<PublishToMavenRepository>().configureEach { mustRunAfter(cleanAndroidDist) }

val packageAndroid = tasks.register("packageAndroid") {
    group = "package"
    description = "Builds a Maven repository with the Android library in dist/android"
    dependsOn(cleanAndroidDist, "publishAndroidPublicationToDistRepository")
}

val packageIos = tasks.register<Sync>("packageIos") {
    group = "package"
    description = "Builds a Swift package with the XCFramework in dist/ios"
    dependsOn("assembleSharedCoreReleaseXCFramework")
    from(layout.buildDirectory.dir("XCFrameworks/release")) { include("SharedCore.xcframework/**") }
    from("swift-package/Package.swift")
    into(distDir.dir("ios"))
}

val packageWeb = tasks.register<Exec>("packageWeb") {
    group = "package"
    description = "Builds an npm tarball in dist/web"
    dependsOn("jsBrowserProductionLibraryDistribution")
    val output = distDir.dir("web").asFile
    val packed = layout.buildDirectory.dir("webPackage").get().asFile
    workingDir(layout.buildDirectory.dir("dist/js/productionLibrary"))
    // A Gradle daemon started by an IDE may have another PATH, so look npm up in the PATH of the caller.
    val npm = providers.environmentVariable("PATH").get().split(File.pathSeparator)
        .map { File(it, "npm") }.firstOrNull { it.canExecute() }?.path ?: "npm"
    commandLine(npm, "pack", "--pack-destination", packed.absolutePath)
    doFirst {
        packed.deleteRecursively()
        packed.mkdirs()
        output.mkdirs()
    }
    doLast {
        val tarball = packed.listFiles()!!.single()
        // Replace the package in one step, because a running web sample may read it at any moment.
        Files.move(tarball.toPath(), output.resolve(tarball.name).toPath(), StandardCopyOption.ATOMIC_MOVE)
        output.listFiles()!!.filter { it.name != tarball.name }.forEach { it.deleteRecursively() }
    }
}

tasks.register("packageAll") {
    group = "package"
    description = "Builds all packages in dist/"
    dependsOn(packageAndroid, packageIos, packageWeb)
}
