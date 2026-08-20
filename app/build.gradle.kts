plugins {
    application
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":common"))
    implementation("commons-cli:commons-cli:1.10.0")

    implementation("com.formdev:flatlaf:3.4")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "zeliusdev.lambdaAttackPlus.App"
}

tasks.shadowJar {
    archiveFileName.set("LambdaAttackPlus-${project.version}.jar")
    manifest {
        attributes(
            "Main-Class" to application.mainClass.get()
        )
    }

    dependsOn(
        ":versions:v1_21_9:shadowJar",
        ":versions:v1_21_11:shadowJar",
        ":versions:v26_2:shadowJar"
    )

    from(project(":versions:v1_21_9").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_9.jar" }
    }

    from(project(":versions:v1_21_11").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_11.jar" }
    }

    from(project(":versions:v26_2").tasks.named("shadowJar")) {
        into("versions")
        rename { "v26_2.jar" }
    }

}

tasks.build {
    dependsOn(tasks.shadowJar)
}


val prepareVersionJars = tasks.register("prepareVersionJars") {

    dependsOn(
        ":versions:v1_21_9:shadowJar",
        ":versions:v1_21_11:shadowJar",
        ":versions:v26_2:shadowJar"
    )

    doLast {

        val outputDir = rootProject.layout.projectDirectory
            .dir("versions")
            .asFile

        outputDir.mkdirs()

        val v1219 = project(":versions:v1_21_9")
            .tasks
            .named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar")
            .get()
            .archiveFile
            .get()
            .asFile

        val v12111 = project(":versions:v1_21_11")
            .tasks
            .named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar")
            .get()
            .archiveFile
            .get()
            .asFile

        val v262 = project(":versions:v26_2")
            .tasks
            .named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar")
            .get()
            .archiveFile
            .get()
            .asFile

        v1219.copyTo(
            outputDir.resolve("v1_21_9.jar"),
            overwrite = true
        )

        v12111.copyTo(
            outputDir.resolve("v1_21_11.jar"),
            overwrite = true
        )

        v262.copyTo(
            outputDir.resolve("v26_2.jar"),
            overwrite = true
        )

        println("Version JARs prepared:")
        println("  ${outputDir.resolve("v1_21_9.jar")}")
        println("  ${outputDir.resolve("v1_21_11.jar")}")
        println("  ${outputDir.resolve("v26_2.jar")}")
    }
}


tasks.named<JavaExec>("run") {
    dependsOn(prepareVersionJars)

    systemProperty(
        "lambda.projectDir",
        rootProject.projectDir.absolutePath
    )
}
