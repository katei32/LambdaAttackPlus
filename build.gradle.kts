plugins {
    java
}

allprojects {
    group = "zeliusdev.lambdaAttackPlus"
    version = "1.0.0"

    repositories {
        mavenCentral()

        maven {
            name = "opencollab"
            url = uri("https://repo.opencollab.dev/main/")
        }
    }
}

subprojects {
    apply(plugin = "java")

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
