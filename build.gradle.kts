import java.security.MessageDigest
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

plugins {
    java
    id("org.teavm") version "0.17.1"
    id("com.diffplug.spotless") version "8.12.0"
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    implementation(teavm.libs.jsoApis)

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.5.1")
}

tasks.test {
    useJUnitPlatform()
}

teavm.js {
    mainClass = "lurkingfear.game.infrastructure.LurkingFear"
    targetFileName = "lurking-fear.js"
    moduleType = org.teavm.gradle.api.JSModuleType.ES2015
}

val siteVersion =
    providers
        .environmentVariable("GITHUB_SHA")
        .map { it.take(7) }
        .orElse("lokal")

val siteVersionLabel =
    providers
        .environmentVariable("GITHUB_SHA")
        .map { sha ->
            val buildTime =
                ZonedDateTime
                    .now(ZoneId.of("Europe/Berlin"))
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'"))
            "${sha.take(7)} vom $buildTime"
        }.orElse("lokal")

object Precache {
    const val SERVICE_WORKER = "sw.js"
    const val PLACEHOLDER = "@PRECACHE@"

    fun entries(site: File): List<String> =
        site
            .walkTopDown()
            .filter { it.isFile && it.name != SERVICE_WORKER }
            .sortedBy { it.relativeTo(site).invariantSeparatorsPath }
            .map { entry(it.relativeTo(site).invariantSeparatorsPath, sha256(it)) }
            .toList()

    fun manifest(site: File): String = entries(site).joinToString(",\n  ", "[\n  ", "\n]")

    private fun entry(
        path: String,
        revision: String,
    ): String = "{\"path\": \"$path\", \"revision\": \"$revision\"}"

    private fun sha256(file: File): String =
        MessageDigest
            .getInstance("SHA-256")
            .digest(file.readBytes())
            .joinToString("") { "%02x".format(it) }
}

val siteDirectory = layout.buildDirectory.dir("site")

val assembleSite =
    tasks.register<Sync>("assembleSite") {
        val version = siteVersion
        val versionLabel = siteVersionLabel
        inputs.property("version", version)
        inputs.property("versionLabel", versionLabel)
        from("src/main/webapp") {
            filesMatching("index.html") {
                filter { line ->
                    line
                        .replace("@VERSION_LABEL@", versionLabel.get())
                        .replace("@VERSION@", version.get())
                }
            }
        }
        from(tasks.named("generateJavaScript")) {
            into("js")
        }
        into(siteDirectory)
        preserve {
            include(Precache.SERVICE_WORKER)
        }
    }

val writeServiceWorker =
    tasks.register("writeServiceWorker") {
        val site = siteDirectory
        val template = layout.projectDirectory.file("src/main/serviceworker/sw.js")
        dependsOn(assembleSite)
        inputs
            .files(fileTree(site) { exclude(Precache.SERVICE_WORKER) })
            .withPropertyName("site")
        inputs.file(template).withPropertyName("template")
        outputs.file(site.map { it.file(Precache.SERVICE_WORKER) })
        doLast {
            val siteRoot = site.get().asFile
            val serviceWorker =
                template.asFile
                    .readText()
                    .replace(Precache.PLACEHOLDER, Precache.manifest(siteRoot))
            siteRoot.resolve(Precache.SERVICE_WORKER).writeText(serviceWorker)
        }
    }

val verifyPrecache =
    tasks.register("verifyPrecache") {
        val site = siteDirectory
        dependsOn(writeServiceWorker)
        doLast {
            val siteRoot = site.get().asFile
            val serviceWorker = siteRoot.resolve(Precache.SERVICE_WORKER).readText()
            check(!serviceWorker.contains(Precache.PLACEHOLDER)) {
                "${Precache.SERVICE_WORKER} still contains ${Precache.PLACEHOLDER}"
            }
            val missing = Precache.entries(siteRoot).filterNot { serviceWorker.contains(it) }
            check(missing.isEmpty()) {
                "${Precache.SERVICE_WORKER} lacks current entries: $missing"
            }
        }
    }

tasks.named("build") {
    dependsOn(writeServiceWorker)
}

tasks.named("check") {
    dependsOn(verifyPrecache)
}

spotless {
    java {
        googleJavaFormat()
    }
    kotlinGradle {
        ktlint()
    }
}
