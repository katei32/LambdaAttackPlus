plugins {
    application
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":versions:v1_21_11"))

    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "zeliusdev.lambdaAttackPlus.LambdaAttackPlus"
}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    archiveFileName.set("LambdaAttackPlus.jar")

    manifest {
        attributes(
            "Main-Class" to application.mainClass.get()
        )
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
