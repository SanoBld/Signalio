import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(25)
    jvm {
        mainRun { mainClass = "app.signalio.desktop.MainKt" }
    }
    sourceSets {
        jvmMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.koin.core)
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

compose.desktop {
    application {
        mainClass = "app.signalio.desktop.MainKt"
        // Run and package with the JDK 25 toolchain, not whatever JAVA_HOME points to.
        javaHome =
            javaToolchains
                .launcherFor { languageVersion = JavaLanguageVersion.of(25) }
                .get()
                .metadata.installationPath.asFile.absolutePath
        // Memory footprint. The JVM defaults suit servers (heap up to 1/4 of the RAM, kept once grown);
        // a single-window app needs far less. Rendering memory (Skia) is native and not affected.
        jvmArgs +=
            listOf(
                "-XX:+IgnoreUnrecognizedVMOptions", // an older JVM skips unknown flags instead of refusing to start
                "-XX:+UseSerialGC", // smallest GC overhead; pauses stay short on a heap this size
                "-Xms24m",
                "-Xmx512m", // hard cap; real use is far lower
                "-XX:MinHeapFreeRatio=10",
                "-XX:MaxHeapFreeRatio=30", // shrink the heap after collections instead of keeping it
                "-XX:+UseCompactObjectHeaders", // JDK 25: 8-byte object headers, ~10-20% less heap
                "-XX:+UseStringDeduplication",
                "-XX:ReservedCodeCacheSize=64m",
                "-XX:CICompilerCount=2",
            )
        buildTypes.release.proguard {
            configurationFiles.from(project.file("proguard-rules.pro"))
        }
        nativeDistributions {
            val os = System.getProperty("os.name").lowercase()
            when {
                "win" in os -> targetFormats(TargetFormat.Exe, TargetFormat.Msi)
                "mac" in os -> targetFormats(TargetFormat.Dmg)
                else -> targetFormats(TargetFormat.Deb, TargetFormat.Rpm)
            }
            packageName = "Signalio"
            packageVersion = "1.0." + (System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0)
            description = "Modern Wi-Fi analyzer"
            vendor = "Signalio"
            licenseFile.set(rootProject.file("LICENSE"))
            modules("java.sql", "jdk.unsupported", "java.prefs", "java.management", "jdk.management")
            windows {
                iconFile.set(project.file("src/jvmMain/resources/icons/signalio.ico"))
                menuGroup = "Signalio"
                perUserInstall = true
                upgradeUuid = "6d1c7a62-6f0b-4a54-9f5e-5a1f7a2e4b10"
            }
            linux { iconFile.set(project.file("src/jvmMain/resources/icons/signalio.png")) }
            macOS {
                iconFile.set(project.file("src/jvmMain/resources/icons/signalio.icns"))
                bundleID = "app.signalio"
            }
        }
    }
}
