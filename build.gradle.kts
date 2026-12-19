plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val ytdlpAndroidVersion = (project.findProperty("YTDLP_ANDROID_VERSION") as String?) ?: "0.17.2"
val ndkVer = (project.findProperty("NDK_VERSION") as String?) ?: "26.1.10909125"
val cmakeVer = (project.findProperty("CMAKE_VERSION") as String?) ?: "3.22.1"

android {
    namespace = "id.ytstt.app"
    compileSdk = 34
    ndkVersion = ndkVer

    defaultConfig {
        applicationId = "id.ytstt.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        ndk {
            // Khusus arsitektur HP Android modern agar ukuran APK tetap terkendali
            abiFilters += listOf("arm64-v8a")
        }

        externalNativeBuild {
            cmake {
                arguments += listOf(
                    "-DANDROID_STL=c++_shared",
                    "-DWHISPER_CPP_DIR=${rootProject.projectDir}/third_party/whisper.cpp",
                    "-DGGML_NATIVE=OFF",
                    "-DGGML_OPENMP=OFF",
                    "-DGGML_LLAMAFILE=OFF",
                    "-DWHISPER_BUILD_TESTS=OFF",
                    "-DWHISPER_BUILD_EXAMPLES=OFF",
                    "-DWHISPER_BUILD_SERVER=OFF",
                    "-DWHISPER_SDL2=OFF",
                    "-DBUILD_SHARED_LIBS=OFF"
                )
                cppFlags += listOf("-std=c++17", "-O3")
            }
        }
    }

    buildFeatures {
        viewBinding = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = cmakeVer
        }
    }

    packaging {
        jniLibs {
            // Wajib true agar youtubedl-android bisa mengekstrak biner Python & FFmpeg saat install
            useLegacyPackaging = true
        }
    }

    androidResources {
        // Jangan mengompres model .bin bila ikut dibundel ke assets/models/
        noCompress += listOf("bin")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.9.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // youtubedl-android: menyematkan Python, yt-dlp, dan FFmpeg di dalam APK
    implementation("io.github.junkfood02.youtubedl-android:library:$ytdlpAndroidVersion")
    implementation("io.github.junkfood02.youtubedl-android:ffmpeg:$ytdlpAndroidVersion")
}
