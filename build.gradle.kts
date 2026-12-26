import java.util.Properties

plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

val pack = Properties().apply { file("pack.properties").inputStream().use { load(it) } }
val packFile = file("resourcepack/TPoD-Ressourcenpaket-${pack.getProperty("version")}.zip")
version = file("src/main/resources/plugin.yml").readLines().first { it.startsWith("version:") }.substringAfter(":").trim()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}
val legacy = sourceSets.create("legacy")
val generated = layout.buildDirectory.dir("assembled")
val assembleLegacy by tasks.registering(JavaExec::class) {
    dependsOn(legacy.classesTaskName)
    classpath = legacy.runtimeClasspath
    mainClass.set("BuildLegacy")
    args(generated.get().asFile.absolutePath)
    inputs.files(legacy.output)
    outputs.dir(generated)
    doFirst { project.delete(generated) }
}
tasks.named<JavaCompile>(legacy.compileJavaTaskName) {
    options.encoding = "UTF-8"
    options.isFork = true
    options.forkOptions.memoryMaximumSize = "3g"
}
val sqlite by configurations.creating
val userShop by tasks.registering(Jar::class) {
    archiveFileName.set("usershop-integrated.jar")
    destinationDirectory.set(layout.buildDirectory.dir("module"))
    from(assembleLegacy) { include("de/maxzwo/usershop/**") }
    from("src/usershop/resources")
}

dependencies {
    add(legacy.implementationConfigurationName, "org.ow2.asm:asm:9.9.1")
    sqlite("org.xerial:sqlite-jdbc:3.49.1.0") { isTransitive = false }
    paperweight.paperDevBundle("26.3.build.+")
    compileOnly(files(generated))
}
java.toolchain.languageVersion.set(JavaLanguageVersion.of(26))
tasks.compileJava {
    dependsOn(assembleLegacy)
    options.encoding = "UTF-8"
    options.release.set(25)
}
tasks.jar {
    archiveFileName.set("TPoD-Core-${project.version}.jar")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(packFile) { rename { "TPoD-Ressourcenpaket.zip" } }
    from("src/main/java/de/maxzwo/tpodcore") {
        include("*.java")
        into("META-INF/tpod-patches")
    }
    from(assembleLegacy) { exclude("de/maxzwo/usershop/**") }
    from(userShop) { into("modules") }
    from({ zipTree(sqlite.singleFile) }) {
        include("org/sqlite/**", "META-INF/maven/org.xerial/sqlite-jdbc/LICENSE*")
    }
}
