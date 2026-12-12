plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.apollo3Graph)
    id("kotlin-parcelize")
    id("com.google.dagger.hilt.android")
    kotlin("kapt")
}

if (file("google-services.json").isFile()) {
    apply(plugin = "com.google.gms.google-services")
}

fun configString(name: String, default: String = ""): String =
    (providers.gradleProperty(name).orNull ?: default)
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .let { "\"$it\"" }


android {
    namespace = "com.example.dobrodel"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.dobrodel"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "API_URL", configString("dobrodelApiUrl", "http://10.0.2.2:8000"))
        buildConfigField("String", "MAPKIT_API_KEY", configString("dobrodelMapKitKey"))
        buildConfigField("String", "PROJECT_PUBLIC_URL", configString("dobrodelProjectPublicUrl"))
        buildConfigField("String", "TELEGRAM_URL", configString("dobrodelTelegramUrl"))

        ndk {
            abiFilters.addAll(listOf("armeabi-v7a", "arm64-v8a"))
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }




}

apollo {
    service("service")
    {
        packageName.set("com.example")
        schemaFile.set(file("src/main/graphql/schema.graphqls"))
        generateKotlinModels.set(true)
        generateOptionalOperationVariables = false

        mapScalar("String", "kotlin.String")
        mapScalar("Int", "kotlin.Int")

        introspection {
            endpointUrl.set(providers.gradleProperty("dobrodelSchemaUrl").orElse("http://127.0.0.1:8000/graphql").get())
            // Remove schemaFile from here
        }
    }
}

tasks.register("updateSchema") {
    dependsOn("downloadApolloSchema")
}

dependencies {
    implementation(libs.lottie.compose)
    implementation("androidx.compose.material3:material3:1.2.0")
    implementation ("androidx.compose.material3:material3-window-size-class:1.2.0")
    implementation("androidx.navigation:navigation-compose:2.8.8")
    implementation(libs.apollo.runtime)
    implementation("com.google.dagger:hilt-android:2.55")
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.view)
    implementation(libs.firebase.messaging.ktx)
    kapt("com.google.dagger:hilt-android-compiler:2.55")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation("aws.sdk.kotlin:s3:1.4.37")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("com.apollographql.apollo3:apollo-http-cache:3.8.5")
    implementation("com.apollographql.apollo3:apollo-normalized-cache:3.8.5")
    implementation("com.apollographql.apollo3:apollo-adapters:3.8.5")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("io.coil-kt.coil3:coil-compose:3.1.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.1.0")
    implementation("androidx.navigation:navigation-compose:2.6.0-alpha01")
    implementation ("com.yandex.android:maps.mobile:4.12.0-full")
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")
    implementation("com.google.accompanist:accompanist-swiperefresh:0.27.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.google.zxing:core:3.5.2")
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("io.github.mr0xf00:easycrop:0.1.1")
    implementation("io.github.rroohit:ImageCropView:3.1.1")
    implementation("com.google.accompanist:accompanist-systemuicontroller:0.36.0")

    implementation(platform("com.google.firebase:firebase-bom:33.13.0"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}