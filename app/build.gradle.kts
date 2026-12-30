plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "mx.inea.rpa"
    compileSdk = 34

    defaultConfig {
        applicationId = "mx.inea.rpa"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
        resValue("string", "app_name", "Grabador Macros")
        buildConfigField("String", "AGENT_ID", "\"generico\"")
    }

    // Una app RPA por agente: mismo código, applicationId y nombre distintos,
    // instalables lado a lado en el mismo teléfono sin pisarse.
    flavorDimensions += "agente"
    productFlavors {
        create("rubencito") {
            dimension = "agente"
            applicationId = "mx.inea.rpa.rubencito"
            resValue("string", "app_name", "Macros Rubencito")
            buildConfigField("String", "AGENT_ID", "\"rubencito\"")
        }
        create("ricardito") {
            dimension = "agente"
            applicationId = "mx.inea.rpa.ricardito"
            resValue("string", "app_name", "Macros Ricardito")
            buildConfigField("String", "AGENT_ID", "\"ricardito\"")
        }
        create("estebitan") {
            dimension = "agente"
            applicationId = "mx.inea.rpa.estebitan"
            resValue("string", "app_name", "Macros Estebitan")
            buildConfigField("String", "AGENT_ID", "\"estebitan\"")
        }
        create("nubecita") {
            dimension = "agente"
            applicationId = "mx.inea.rpa.nubecita"
            resValue("string", "app_name", "Macros Nubecita")
            buildConfigField("String", "AGENT_ID", "\"nubecita\"")
        }
        create("planets") {
            dimension = "agente"
            applicationId = "mx.inea.rpa.planets"
            resValue("string", "app_name", "Macros Planets")
            buildConfigField("String", "AGENT_ID", "\"planets\"")
        }
        create("felipito") {
            dimension = "agente"
            applicationId = "mx.inea.rpa.felipito"
            resValue("string", "app_name", "Macros Felipito")
            buildConfigField("String", "AGENT_ID", "\"felipito\"")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { buildConfig = true }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    // ML Kit Text Recognition on-device (modelo empaquetado, sin red):
    // se usa de verdad en MacroAccessibilityService.buscarTextoYTocar()
    // para localizar texto en la captura de pantalla y tocarlo.
    implementation("com.google.mlkit:text-recognition:16.0.1")
}
