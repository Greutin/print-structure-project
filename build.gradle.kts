plugins {
    id("java")
    application
}

group = "com.dbakanov"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
}

application {
    mainClass.set("com.dbakanov.Main")
}

tasks.jar {
    manifest {
        attributes(
            "Main-Class" to "com.dbakanov.Main"
        )
    }

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.test {
    useJUnitPlatform()
}