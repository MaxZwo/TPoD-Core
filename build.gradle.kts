import java.util.Properties

plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

val base = file("build-base/TPoD-Core-1.0.669.jar")
val pack = Properties().apply { file("pack.properties").inputStream().use { load(it) } }
val packFile = file("resourcepack/TPoD-Ressourcenpaket-${pack.getProperty("version")}.zip")
version = file("src/main/resources/plugin.yml").readLines().first { it.startsWith("version:") }.substringAfter(":").trim()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}
dependencies {
    paperweight.paperDevBundle("26.3.build.+")
    compileOnly(files(base))
}
java.toolchain.languageVersion.set(JavaLanguageVersion.of(26))
tasks.compileJava {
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
    from(zipTree(base)) {
        exclude("META-INF/MANIFEST.MF", "plugin.yml", "TPoD-Ressourcenpaket.zip")
    }
}
