plugins {
    base
}

allprojects {
    group = "xyz.daikirai"
    version = "1.0.0"
}

tasks.named("build") {
    dependsOn(":client:build", ":loader:build")
}
