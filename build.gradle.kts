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

val distributionJar = tasks.register<Copy>("distributionJar") {
    dependsOn(":core:shadowJar")

    from(project(":core").layout.buildDirectory.dir("libs"))

    into(layout.buildDirectory.dir("libs"))

    include("LambdaAttackPlus-*.jar")
}

tasks.build {
    dependsOn(distributionJar)
}
