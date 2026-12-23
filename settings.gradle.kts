pluginManagement {
    includeBuild("gradle/domestic-jdk-resolver")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("com.littleclicker.domestic-jdk-resolver")
}
toolchainManagement {
    jvm {
        javaRepositories {
            repository("domestic-jdk-mirrors") {
                resolverClass.set(com.example.littleclicker.gradle.DomesticJdkToolchainResolver::class.java)
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "LittleClicker"
include(":app")
