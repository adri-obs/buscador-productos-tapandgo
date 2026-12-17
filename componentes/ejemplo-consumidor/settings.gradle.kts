rootProject.name = "ejemplo-consumidor"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        mavenLocal()
        val repo = providers.gradleProperty("gpr.repository").orNull
        if (repo != null) {
            maven {
                url = uri("https://maven.pkg.github.com/$repo")
                credentials {
                    username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                    password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
                }
            }
        }
    }
}

// Alternativa del guion: usar la librería desde el proyecto contiguo sin publicar.
// Desactivada por defecto para comprobar las coordenadas Maven de forma aislada.
if (providers.gradleProperty("usarProyectoLocal").orNull == "true") {
    includeBuild("../..") {
        dependencySubstitution {
            substitute(module("org.tapandgo:componentes")).using(project(":componentes"))
        }
    }
}
