plugins {
    java
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":common"))
    implementation("org.geysermc.mcprotocollib:protocol:1.21.11-SNAPSHOT")
}

tasks.shadowJar {
    archiveFileName.set("v1_21_11.jar")
}
