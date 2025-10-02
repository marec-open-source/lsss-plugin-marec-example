plugins {
    `java-library`
}

version = "0.1"

val lsssSourceDir = file(System.getenv("LSSS_SOURCE_DIR"))

repositories {
    maven {
        url = uri("https://repo.osgeo.org/repository/release/")
    }
    mavenCentral()
    maven {
        url = uri("https://marec.no/maven/")
    }
}

val myLibsConfiguration by configurations.registering
val myLibs = listOf(
    "org.geotools:gt-referencing:33.2",
)

dependencies {
    compileOnly("no.marec.lsss:marec-lsss-api:1.0.0")
    compileOnly("com.fasterxml.jackson.core:jackson-databind:2.20.0")
    runtimeOnly(fileTree("$lsssSourceDir/lsss/release/build/exploded/lib/jar"))
    myLibs.forEach {
        implementation(it)
        myLibsConfiguration(it)
    }
}

tasks.register<Exec>("prepareLsssSourceDir") {
    group = "lsss-plugin"
    workingDir = lsssSourceDir
    commandLine(
        if (File.separator == "/") "gradlew" else "gradlew.bat",
        ":lsss:release:dist",
    )
}

val helpBuild = tasks.register<Exec>("helpBuild") {
    group = "lsss-plugin"
    workingDir = lsssSourceDir
    commandLine(
        if (File.separator == "/") "gradlew" else "gradlew.bat",
        ":lsss:api:lsssPluginHelpBuild",
        "-PlsssPluginHelpBuild.helpDir=${file("src/main/resources/no/marec/example/resources/help")}",
        "-PlsssPluginHelpBuild.version=$version",
    )
}

val dist = tasks.register<Copy>("dist") {
    group = "lsss-plugin"
    dependsOn(tasks.jar, helpBuild)
    into(layout.buildDirectory.dir("exploded"))
    into("lib") {
        from(tasks.jar.get().archiveFile)
        from(myLibsConfiguration)
    }
}

tasks.register<Zip>("distZip") {
    group = "lsss-plugin"
    dependsOn(dist)
    into("marecExample") {
        from(dist.get().destinationDir)
    }
}

tasks.register<JavaExec>("runLsss") {
    group = "lsss-plugin"
    classpath(sourceSets.main.get().runtimeClasspath)
    mainClass = "no.marec.lsss.api.util.development.DevStartLsssMain"
}
