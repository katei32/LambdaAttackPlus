pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()

        maven {
            name = "opencollab"
            url = uri("https://repo.opencollab.dev/main/")
        }
    }
}

rootProject.name = "LambdaAttackPlus"

include(":core")
include(":versions:v1_21_4")
include(":versions:v1_21_5")
include(":versions:v1_21_6")
include(":versions:v1_21_11")
include(":versions:v1_21_9")
include(":versions:v1_21_7")
include(":versions:v26_2")
include(":versions:v26_1")
include(":versions:v26_3")
include(":common")
