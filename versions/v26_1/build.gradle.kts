

plugins {
    java
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":common"))
    implementation("org.geysermc.mcprotocollib:protocol:26.1-SNAPSHOT")
}

tasks.shadowJar {
    archiveFileName.set("v26_1.jar")
}
