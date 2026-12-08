import java.util.Properties

plugins {
    alias(libs.plugins.maxcare.android.application)
    alias(libs.plugins.maxcare.hilt)
}

android {
    namespace = "uz.maxcare.kids"

    defaultConfig {
        applicationId = "uz.maxcare.kids"
        versionCode = 1
        versionName = "1.0.0"
    }

    // Ключ загрузки Google Play — в android/keystore.properties (не в git, заполняет владелец).
    // Без файла release остаётся неподписанным: Play Console такую сборку не примет.
    // Отладочным ключом не подписываем намеренно: первая загрузка закрепляет ключ загрузки,
    // а обновить MaxCare Kids в режиме Device Owner можно только той же подписью.
    val keystoreProperties = Properties()
    val keystoreFile = rootProject.file("keystore.properties")
    if (keystoreFile.exists()) {
        keystoreFile.inputStream().use(keystoreProperties::load)
    }
    signingConfigs {
        if (!keystoreProperties.isEmpty) {
            create("upload") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("upload")
        }
    }

    androidResources {
        generateLocaleConfig = true
    }

    lint {
        checkDependencies = true
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":protection"))
    implementation(project(":accessibility"))
    implementation(project(":netfilter"))
    implementation(project(":ml"))
    implementation(project(":blocker"))
    implementation(project(":location"))
    implementation(project(":reports"))
    implementation(project(":setup"))
}
