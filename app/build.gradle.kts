plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val uploadStore = providers.environmentVariable("BATTERYCUTNESS_KEYSTORE")
val uploadPassword = providers.environmentVariable("BATTERYCUTNESS_KEYSTORE_PASSWORD")

android {
    namespace = "com.deploydulupulangnanti.batterycutness"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.deploydulupulangnanti.batterycutness"
        minSdk = 24
        targetSdk = 36
        versionCode = 6
        versionName = "1.0.5"
    }

    if (uploadStore.isPresent && uploadPassword.isPresent) {
        signingConfigs.create("upload") {
            storeFile = file(uploadStore.get())
            storePassword = uploadPassword.get()
            keyAlias = "batterycutness"
            keyPassword = uploadPassword.get()
            storeType = "JKS"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("upload")
        }
    }
    buildFeatures { compose = true }
    sourceSets["main"].assets.srcDir(rootProject.file("docs"))
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}

dependencies {
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.material3:material3:1.4.0")
    testImplementation("junit:junit:4.13.2")
}
