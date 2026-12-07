plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

// The SDK's version: sent with the SDK's requests and published to Maven.
val sdkVersion = "1.1.0"

android {
    namespace = "com.useletterbox"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
        buildConfigField("String", "SDK_VERSION", "\"$sdkVersion\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    publishing {
        singleVariant("release") { withSourcesJar() }
    }
}

kotlin {
    explicitApi()
    // Readable by apps on Kotlin 2.1 and later, with the standard library they already have.
    compilerOptions {
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
    }
    coreLibrariesVersion = "2.2.0"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.process)
    // LetterboxTheme takes a Compose FontFamily.
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(libs.kotlinx.coroutines.test)
}

// Apps get the SDK from Letterbox's own Maven repository,
// https://www.useletterbox.com/maven (the site's public/maven folder). To
// release, from the Letterbox repo:
//
//   cd sdk/android && ./gradlew :letterbox:publish -PletterboxMavenRepo=$PWD/../../public/maven
//
// then commit public/maven. Published versions are never changed or removed:
// apps already depend on them.
publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.useletterbox"
            artifactId = "letterbox"
            version = sdkVersion
            afterEvaluate { from(components["release"]) }
            pom {
                name.set("Letterbox")
                description.set("Support chat for Android apps, answered from the Letterbox inbox.")
                url.set("https://github.com/useLetterbox/letterbox-android")
                licenses {
                    license {
                        name.set("Letterbox SDK License")
                        url.set("https://github.com/useLetterbox/letterbox-android/blob/main/LICENSE")
                        distribution.set("repo")
                    }
                }
                organization {
                    name.set("Letterbox")
                    url.set("https://www.useletterbox.com")
                }
                developers {
                    developer {
                        name.set("Letterbox")
                        email.set("hello@useletterbox.com")
                    }
                }
                scm {
                    url.set("https://github.com/useLetterbox/letterbox-android")
                    connection.set("scm:git:https://github.com/useLetterbox/letterbox-android.git")
                }
            }
        }
    }
    repositories {
        maven {
            name = "site"
            url = uri((findProperty("letterboxMavenRepo") as String?) ?: layout.buildDirectory.dir("repo").get().asFile.path)
        }
    }
}
