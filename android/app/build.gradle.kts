plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}
val debugKeystore = providers.gradleProperty("dp30DebugKeystore").orNull
    ?: if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
        "${providers.environmentVariable("HOME").get()}/.android/debug.keystore"
    } else null

android {
    namespace = "ru.tulsu.dp30"
    compileSdk = 35
    defaultConfig {
        applicationId = "ru.tulsu.dp30"
        minSdk = 29
        targetSdk = 35
        versionCode = 3
        versionName = "1.1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        debugKeystore?.let { path ->
            val store = file(path)
            require(store.isFile) { "Debug signing keystore not found: $store" }
            getByName("debug").storeFile = store
        }
    }
    buildFeatures { compose = true }
    providers.gradleProperty("dp30DemoRes").orNull?.let { resourceDir ->
        buildTypes.create("demo") { initWith(buildTypes.getByName("debug")); matchingFallbacks += "debug" }
        sourceSets["demo"].res.srcDir(resourceDir)
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }
kapt { arguments { arg("room.schemaLocation", "$projectDir/schemas") } }
dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.06.01"))
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
    implementation("androidx.room:room-runtime:2.7.2")
    implementation("androidx.room:room-ktx:2.7.2")
    kapt("androidx.room:room-compiler:2.7.2")
    implementation("androidx.work:work-runtime-ktx:2.10.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
