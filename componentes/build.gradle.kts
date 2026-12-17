import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    `maven-publish`
}

group = "org.tapandgo"
version = "1.0.0"

kotlin {
    explicitApi()
    jvm {
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
    }
    android {
        namespace = "org.tapandgo.componentes"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
    }
    sourceSets.commonMain.dependencies {
        implementation(libs.compose.runtime)
        implementation(libs.compose.foundation)
        implementation(libs.compose.material3)
        api(libs.compose.ui)
        implementation(libs.compose.uiToolingPreview)
    }
    sourceSets.jvmTest.dependencies {
        implementation(libs.kotlin.testJunit)
        implementation(compose.desktop.currentOs)
    }
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            // Configure gpr.repository with the actual GitHub owner/repository.
            url = uri(providers.gradleProperty("gpr.repository").orElse(providers.environmentVariable("GITHUB_REPOSITORY"))
                .map { "https://maven.pkg.github.com/$it" }
                .orElse("https://maven.pkg.github.com/adri-obs/buscador-productos-tapandgo").get())
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
        }
    }
}


tasks.withType<Test>().configureEach {
    systemProperty("skiko.data.path", layout.buildDirectory.dir("skiko").get().asFile.absolutePath)
}

// Align Compose's transitive Lifecycle artifacts with the project's version catalog.
// Constraints do not introduce dependencies or a ViewModel into the component API.
dependencies {
    constraints {
        val lifecycleVersion = libs.versions.androidx.lifecycle.get()
        listOf("lifecycle-common", "lifecycle-runtime", "lifecycle-runtime-compose",
            "lifecycle-viewmodel", "lifecycle-viewmodel-savedstate").forEach { artifact ->
            add("commonMainImplementation", "org.jetbrains.androidx.lifecycle:$artifact:$lifecycleVersion")
        }
        add("androidMainImplementation", "androidx.lifecycle:lifecycle-process:$lifecycleVersion")
    }
}
