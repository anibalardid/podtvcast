plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val podtvKeystore = providers.environmentVariable("PODTV_KEYSTORE").orNull
val podtvStorePass = providers.environmentVariable("PODTV_STORE_PASS").orNull
val podtvKeyPass = providers.environmentVariable("PODTV_KEY_PASS").orNull
val hasReleaseSigning = listOf(podtvKeystore, podtvStorePass, podtvKeyPass).all { !it.isNullOrBlank() }

android {
    namespace = "com.podtvcast.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.podtvcast.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 16
        versionName = "1.0.12"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(podtvKeystore!!)
                storePassword = podtvStorePass!!
                keyAlias = "podtv"
                keyPassword = podtvKeyPass!!
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }

        create("tvRelease") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

androidComponents {
    onVariants { variant ->
        if (variant.name == "tvRelease") {
            variant.outputs.forEach { output ->
                output.versionCode.set(17)
            }
        }
    }
}

gradle.taskGraph.whenReady {
    val releaseSigningTasks = setOf(
        "assembleRelease",
        "bundleRelease",
        "installRelease",
        "assembleTvRelease",
        "bundleTvRelease",
        "installTvRelease"
    )
    val needsReleaseSigning = allTasks.any { it.name in releaseSigningTasks }
    if (needsReleaseSigning && !hasReleaseSigning) {
        throw GradleException(
            "Release signing requires PODTV_KEYSTORE, PODTV_STORE_PASS, and PODTV_KEY_PASS."
        )
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.tv.material)
    implementation(libs.tv.foundation)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okhttp)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.common)
    debugImplementation(libs.androidx.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.kxml2)
}
