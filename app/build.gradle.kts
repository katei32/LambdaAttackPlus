plugins {
    application
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":common"))
    implementation("commons-cli:commons-cli:1.10.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "zeliusdev.lambdaAttackPlus.App"
}

tasks.shadowJar {
    archiveFileName.set("LambdaAttackPlus.jar")

    manifest {
        attributes(
            "Main-Class" to application.mainClass.get()
        )
    }

    dependsOn(
        ":versions:v1_21_9:shadowJar",
        ":versions:v1_21_11:shadowJar"
    )

    from(project(":versions:v1_21_9").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_9.jar" }
    }

    from(project(":versions:v1_21_11").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_11.jar" }
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
