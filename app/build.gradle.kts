plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("jacoco")
}

val releaseSigningConfigured = listOf(
    "CORPALIV_KEYSTORE_PATH",
    "CORPALIV_KEYSTORE_PASSWORD",
    "CORPALIV_KEY_ALIAS",
    "CORPALIV_KEY_PASSWORD"
).all { providers.environmentVariable(it).orNull?.isNotBlank() == true }

android {
    namespace = "com.example.corpaliv"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.corpaliv"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val storePath = providers.environmentVariable("CORPALIV_KEYSTORE_PATH").orNull
            val storePasswordValue = providers.environmentVariable("CORPALIV_KEYSTORE_PASSWORD").orNull
            val keyAliasValue = providers.environmentVariable("CORPALIV_KEY_ALIAS").orNull
            val keyPasswordValue = providers.environmentVariable("CORPALIV_KEY_PASSWORD").orNull
            if (storePath != null && storePasswordValue != null && keyAliasValue != null && keyPasswordValue != null) {
                storeFile = file(storePath)
                storePassword = storePasswordValue
                keyAlias = keyAliasValue
                keyPassword = keyPasswordValue
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("androidx.navigation:navigation-compose:2.8.9")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    implementation("androidx.activity:activity-compose:1.8.0")
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.13")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    val testRuntime = configurations.named("debugUnitTestRuntimeClasspath")
    doFirst {
        val byteBuddyAgent = testRuntime.get().files.single { it.name.startsWith("byte-buddy-agent-") }
        jvmArgs("-javaagent:${byteBuddyAgent.absolutePath}")
    }
}

tasks.register<org.gradle.testing.jacoco.tasks.JacocoReport>("jacocoDebugUnitTestReport") {
    dependsOn(tasks.named("testDebugUnitTest"))
    reports {
        xml.required.set(true)
        xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/debug/jacoco.xml"))
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/debug/html"))
        csv.required.set(false)
    }
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
        exclude("**/R.class", "**/R\$*.class", "**/BuildConfig.class", "**/Manifest.class")
    })
    executionData.setFrom(fileTree(layout.buildDirectory) {
        include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
    })
}

tasks.register<org.gradle.testing.jacoco.tasks.JacocoReport>("jacocoCoreLogicReport") {
    dependsOn(tasks.named("testDebugUnitTest"))
    reports {
        xml.required.set(true)
        xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/core-logic/jacoco.xml"))
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/core-logic/html"))
        csv.required.set(false)
    }
    sourceDirectories.setFrom(files("src/main/java"))
    val productionClasses = layout.buildDirectory.dir(
        "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes/com/example/corpaliv"
    )
    val corePackages = listOf("Repository", "data", "model", "ui/viewmodel", "validation")
    classDirectories.setFrom(corePackages.map { packagePath ->
        fileTree(productionClasses.map { it.dir(packagePath) }) {
            exclude("**/R.class", "**/R\$*.class", "**/BuildConfig.class", "**/Manifest.class")
        }
    })
    executionData.setFrom(fileTree(layout.buildDirectory) {
        include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
    })
}

tasks.register("verifyReleaseSigningConfiguration") {
    doLast {
        val required = listOf(
            "CORPALIV_KEYSTORE_PATH",
            "CORPALIV_KEYSTORE_PASSWORD",
            "CORPALIV_KEY_ALIAS",
            "CORPALIV_KEY_PASSWORD"
        )
        val missing = required.filter { providers.environmentVariable(it).orNull.isNullOrBlank() }
        if (missing.isNotEmpty()) {
            throw GradleException("Falta configurar la firma release mediante variables de entorno: ${missing.joinToString()}")
        }
        val storePath = providers.environmentVariable("CORPALIV_KEYSTORE_PATH").get()
        if (!file(storePath).isFile) {
            throw GradleException("El archivo de keystore indicado por CORPALIV_KEYSTORE_PATH no existe.")
        }
    }
}

tasks.register("assembleSignedRelease") {
    dependsOn("verifyReleaseSigningConfiguration", "assembleRelease")
}
