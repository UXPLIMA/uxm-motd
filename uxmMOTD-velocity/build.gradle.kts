plugins {
    id("uxm.java")
    id("com.gradleup.shadow")
}

dependencies {
    compileOnly(libs.velocity.api)
    annotationProcessor(libs.velocity.api)

    implementation(project(":uxmMOTD-common"))
    implementation(uxm.uxmlib.common)
    implementation(uxm.configurate.hocon)
    implementation(libs.bstats.velocity)
}

tasks.processResources {
    filteringCharset = "UTF-8"
    val pluginVersion = version.toString()
    inputs.property("version", pluginVersion)
    filesMatching("velocity-plugin.json") { filter { line -> line.replace("\${version}", pluginVersion) } }
}

tasks.jar { archiveClassifier = "thin" }

tasks.shadowJar {
    archiveClassifier = ""
    mergeServiceFiles()
    relocate("com.uxplima.uxmlib", "com.uxplima.motd.libs.uxmlib")
    relocate("org.spongepowered.configurate", "com.uxplima.motd.libs.configurate")
    relocate("com.typesafe.config", "com.uxplima.motd.libs.typesafe")
    relocate("io.leangen.geantyref", "com.uxplima.motd.libs.geantyref")
    relocate("org.bstats", "com.uxplima.motd.libs.bstats")
    dependencies {
        exclude(dependency("org.slf4j:.*:.*"))
        exclude(dependency("net.kyori:.*:.*"))
        exclude(dependency("com.velocitypowered:.*:.*"))
        exclude(dependency("com.google.errorprone:.*:.*"))
        exclude(dependency("org.checkerframework:.*:.*"))
        exclude(dependency("org.jspecify:.*:.*"))
    }
}

tasks.assemble { dependsOn(tasks.shadowJar) }
