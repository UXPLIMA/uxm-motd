plugins {
    id("uxm.java")
}

dependencies {
    api(uxm.uxmlib.common)
    api(uxm.configurate.hocon)

    compileOnly(libs.bundles.adventure)
    testImplementation(libs.bundles.adventure)
}
