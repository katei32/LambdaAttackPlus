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
    dependencies {
        exclude(dependency("io.netty:.*:.*"))
        exclude(dependency("com.nukkitx.fastutil:.*:.*"))
    }
    minimize {
        exclude(dependency("net.kyori:adventure-text-serializer-gson:.*"))
        exclude(dependency("org.cloudburstmc.math:immutable:.*"))
        exclude(dependency("io.netty:netty-common:.*"))
        exclude(dependency("io.jsonwebtoken:.*:.*"))
    }
    archiveFileName.set("v1_21_11.jar")
    // This client uses Minecraft's TCP transport, so Netty's optional QUIC native binaries are unused.
    exclude("META-INF/native/*quiche42*")
}
