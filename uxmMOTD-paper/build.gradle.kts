plugins {
    id("uxm.paper-plugin")
}

uxplima {
    slug = "motd"
}

dependencies {
    implementation(project(":uxmMOTD-common"))
    implementation(uxm.uxmlib.common)
    implementation(uxm.uxmlib.command)
    implementation(uxm.configurate.hocon)
    implementation(uxm.bstats.bukkit)
}
