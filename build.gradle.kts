plugins {
    `java-library`
}

group = "com.nexthome"
version = "1.0.0"
description = "NextHome - Dual-Platform Visual Home Plugin for Paper / Folia 1.21.5+ (Java 21)"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.opencollab.dev/main/")
}

dependencies {
    // Paper API 26.2 & Adventure 5.2.0 (Provides Native Dialog API and modern components)
    compileOnly(fileTree("test-server-26.2/libraries") { include("**/*.jar") })
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    testImplementation(fileTree("test-server-26.2/libraries") { include("**/*.jar") })
    testImplementation("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")

    // GeyserMC Floodgate & Geyser & Cumulus API for Bedrock Form UI
    compileOnly("org.geysermc.floodgate:api:2.2.3-SNAPSHOT")
    compileOnly("org.geysermc.geyser:api:2.10.0-SNAPSHOT")
    compileOnly("org.geysermc.cumulus:cumulus:1.1.2")
    testImplementation("org.geysermc.floodgate:api:2.2.3-SNAPSHOT")
    testImplementation("org.geysermc.geyser:api:2.10.0-SNAPSHOT")
    testImplementation("org.geysermc.cumulus:cumulus:1.1.2")

    // LuckPerms API (Optional soft-dependency)
    compileOnly("net.luckperms:api:5.4")
    testImplementation("net.luckperms:api:5.4")

    // SQLite JDBC (Included in Paper server classpath; added for compile & test)
    compileOnly("org.xerial:sqlite-jdbc:3.47.2.0")
    testImplementation("org.xerial:sqlite-jdbc:3.47.2.0")

    // Testing
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.15.2")
    testImplementation("org.mockito:mockito-junit-jupiter:5.15.2")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.withType<Test> {
    useJUnitPlatform()
    jvmArgs(
        "-Dnet.bytebuddy.experimental=true",
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "-XX:+EnableDynamicAgentLoading"
    )
}

tasks.processResources {
    filteringCharset = "UTF-8"
    val props = mapOf(
        "version" to version,
        "name" to project.name,
        "description" to project.description
    )
    inputs.properties(props)
    filesMatching(listOf("plugin.yml", "paper-plugin.yml")) {
        expand(props)
    }
}
