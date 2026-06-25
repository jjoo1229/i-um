import java.util.Properties

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use(::load)
    }
}

val googleOAuthClientId = localProperties.getProperty("GOOGLE_OAUTH_CLIENT_ID")
    ?: localProperties.getProperty("GOOGLE_SERVER_CLIENT_ID")
    ?: "REPLACE_WITH_GOOGLE_WEB_CLIENT_ID.apps.googleusercontent.com"
val iumApiBaseUrl = localProperties.getProperty("IUM_API_BASE_URL")
    ?: "http://10.0.2.2:8080"
val tossPaymentsClientKey = localProperties.getProperty("TOSS_PAYMENTS_CLIENT_KEY")
    ?: "test_ck_docs_Ovk5rk1EwkEbP0W43n07xlzm"

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.ium.app"
    compileSdk = 35

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.ium.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        resValue("string", "google_oauth_client_id", googleOAuthClientId)
        buildConfigField("String", "IUM_API_BASE_URL", "\"$iumApiBaseUrl\"")
        buildConfigField("String", "TOSS_PAYMENTS_CLIENT_KEY", "\"$tossPaymentsClientKey\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.google.ai.edge.litertlm:litertlm-android:0.13.1")
    implementation("io.coil-kt:coil-compose:2.7.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
