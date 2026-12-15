plugins {
    id("uxm.java") apply false
}

allprojects {
    group = "com.uxplima"
    version = project.findProperty("projectVersion")?.toString() ?: "0.0.1-SNAPSHOT"
}
