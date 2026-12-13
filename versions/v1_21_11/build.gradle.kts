plugins {
    java
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":common"))
    implementation("org.geysermc.mcprotocollib:protocol:1.21.11-SNAPSHOT")
    implementation("net.kyori:adventure-text-serializer-plain:4.17.0")
}

tasks.shadowJar {
    archiveFileName.set("v1_21_11.jar")
    // This client uses Minecraft's TCP transport, so Netty's optional QUIC native binaries are unused.
    exclude("META-INF/native/*quiche42*")
}
