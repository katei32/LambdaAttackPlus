plugins {
    application
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":common"))
    implementation("commons-cli:commons-cli:1.10.0")
    implementation("io.netty:netty-all:4.2.1.Final")
    implementation("com.nukkitx.fastutil:fastutil-int-object-maps:8.5.3")
    implementation("com.nukkitx.fastutil:fastutil-int-int-maps:8.5.3")
    implementation("com.nukkitx.fastutil:fastutil-object-int-maps:8.5.3")

    implementation("com.formdev:flatlaf:3.4")

    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "zeliusdev.lambdaAttackPlus.Main"
}

tasks.shadowJar {
    archiveFileName.set("LambdaAttackPlus-${project.version}.jar")
    // This client uses TCP NIO; optional native transports and DNS resolvers are not required.
    exclude("META-INF/native/**")

    manifest {
        attributes(
            "Main-Class" to application.mainClass.get(),
        )
    }

    dependsOn(
        ":versions:v1_21_4:shadowJar",
        ":versions:v1_21_5:shadowJar",
        ":versions:v1_21_6:shadowJar",
        ":versions:v1_21_7:shadowJar",
        ":versions:v1_21_9:shadowJar",
        ":versions:v1_21_11:shadowJar",
        ":versions:v26_1:shadowJar",
        ":versions:v26_2:shadowJar",
        ":versions:v26_3:shadowJar",
        ":versions:v26_4:shadowJar",
    )

    from(project(":versions:v1_21_4").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_4.jar" }
    }
    from(project(":versions:v1_21_5").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_5.jar" }
    }
    from(project(":versions:v1_21_6").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_6.jar" }
    }
    from(project(":versions:v1_21_7").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_7.jar" }
    }
    from(project(":versions:v1_21_9").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_9.jar" }
    }
    from(project(":versions:v1_21_11").tasks.named("shadowJar")) {
        into("versions")
        rename { "v1_21_11.jar" }
    }
    from(project(":versions:v26_1").tasks.named("shadowJar")) {
        into("versions")
        rename { "v26_1.jar" }
    }
    from(project(":versions:v26_2").tasks.named("shadowJar")) {
        into("versions")
        rename { "v26_2.jar" }
    }
    from(project(":versions:v26_3").tasks.named("shadowJar")) {
        into("versions")
        rename { "v26_3.jar" }
    }
    from(project(":versions:v26_4").tasks.named("shadowJar")) {
        into("versions")
        rename { "v26_4.jar" }
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

val prepareVersionJars =
    tasks.register<Copy>("prepareVersionJars") {

        dependsOn(
            ":versions:v1_21_4:shadowJar",
            ":versions:v1_21_5:shadowJar",
            ":versions:v1_21_6:shadowJar",
            ":versions:v1_21_7:shadowJar",
            ":versions:v1_21_9:shadowJar",
            ":versions:v1_21_11:shadowJar",
            ":versions:v26_2:shadowJar",
            ":versions:v26_1:shadowJar",
            ":versions:v26_3:shadowJar",
            ":versions:v26_4:shadowJar",
        )

        from(project(":versions:v1_21_4").tasks.named("shadowJar")) {
            rename { "v1_21_4.jar" }
        }

        from(project(":versions:v1_21_5").tasks.named("shadowJar")) {
            rename { "v1_21_5.jar" }
        }

        from(project(":versions:v1_21_6").tasks.named("shadowJar")) {
            rename { "v1_21_6.jar" }
        }

        from(project(":versions:v1_21_7").tasks.named("shadowJar")) {
            rename { "v1_21_7.jar" }
        }

        from(project(":versions:v1_21_9").tasks.named("shadowJar")) {
            rename { "v1_21_9.jar" }
        }

        from(project(":versions:v1_21_11").tasks.named("shadowJar")) {
            rename { "v1_21_11.jar" }
        }

        from(project(":versions:v26_2").tasks.named("shadowJar")) {
            rename { "v26_2.jar" }
        }

        from(project(":versions:v26_1").tasks.named("shadowJar")) {
            rename { "v26_1.jar" }
        }

        from(project(":versions:v26_3").tasks.named("shadowJar")) {
            rename { "v26_3.jar" }
        }

        from(project(":versions:v26_4").tasks.named("shadowJar")) {
            rename { "v26_4.jar" }
        }

        into(
            rootProject.layout.projectDirectory
                .dir("versions"),
        )
    }

tasks.named<JavaExec>("run") {
    dependsOn(prepareVersionJars)

    systemProperty(
        "lambda.projectDir",
        rootProject.projectDir.absolutePath,
    )
}
