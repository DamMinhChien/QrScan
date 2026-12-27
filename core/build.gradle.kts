import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.konan.target.HostManager

// Lõi logic thuần Kotlin (phân loại nội dung mã, tạo mã, định dạng...), không phụ thuộc UI hay Android framework.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
}

kotlin {
    jvmToolchain(libs.versions.jvmTarget.get().toInt())

    android {
        namespace = "com.damminhchien.qrscan.core"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.valueOf("JVM_${libs.versions.jvmTarget.get()}"))
        }
        withHostTest {}
    }

    // iOS: chỉ khai trên macOS (Windows/Linux không biên dịch được Kotlin/Native cho iOS nên bỏ qua hẳn).
    // Framework tĩnh QrScanCore, Swift gọi qua `import QrScanCore`; Xcode build qua embedAndSignAppleFrameworkForXcode.
    if (HostManager.hostIsMac) {
        listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "QrScanCore"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
