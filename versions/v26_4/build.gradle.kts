plugins {
    java
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(project(":common"))
    implementation("org.geysermc.mcprotocollib:protocol:26.4-SNAPSHOT")
    implementation("net.kyori:adventure-text-serializer-plain:4.17.0")
}

tasks.shadowJar {
    dependencies {
        exclude(dependency("io.netty:.*:.*"))
        exclude(dependency("com.nukkitx.fastutil:.*:.*"))
    }
    archiveFileName.set("v26_4.jar")
    minimize {
        exclude(dependency("net.kyori:adventure-text-serializer-gson:.*"))
        exclude(dependency("org.cloudburstmc.math:immutable:.*"))
        exclude(dependency("io.netty:netty-common:.*"))
        exclude(dependency("io.jsonwebtoken:.*:.*"))
    }
    // This client uses Minecraft's TCP transport, so Netty's optional QUIC native binaries are unused.
    exclude("META-INF/native/*quiche42*")
}
