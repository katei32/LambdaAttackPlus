plugins {
    java
}

allprojects {
    group = "zeliusdev.lambdaAttackPlus"
    version = "1.0.2"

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

val distributionJar = tasks.register<Copy>("distributionJar") {
    dependsOn(":core:shadowJar")

    from(project(":core").layout.buildDirectory.dir("libs")) {
        include("LambdaAttackPlus-*.jar")
    }

    into(layout.buildDirectory.dir("libs"))
}

tasks.jar {
    enabled = false
}

tasks.build {
    dependsOn(distributionJar)
}
