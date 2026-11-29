plugins {
    kotlin("jvm") version "2.0.21"
}

group = "com.cwr.irrigation"
version = "0.1.0"

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}
