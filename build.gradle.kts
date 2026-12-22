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
    mainClass = "lurkingfear.perception.infrastructure.LurkingFear"
    targetFileName = "lurking-fear.js"
    moduleType = org.teavm.gradle.api.JSModuleType.ES2015
}

val siteVersion =
    providers
        .environmentVariable("GITHUB_SHA")
        .map { it.take(7) }
        .orElse("lokal")

val writeSiteVersion =
    tasks.register("writeSiteVersion") {
        val version = siteVersion
        val versionFile = layout.buildDirectory.file("generated/site-version/version.txt")
        inputs.property("version", version)
        outputs.file(versionFile)
        doLast {
            versionFile.get().asFile.writeText(version.get())
        }
    }

val assembleSite =
    tasks.register<Sync>("assembleSite") {
        val version = siteVersion
        inputs.property("version", version)
        from("src/main/webapp") {
            filesMatching("index.html") {
                filter { line -> line.replace("@VERSION@", version.get()) }
            }
        }
        from(writeSiteVersion)
        from(tasks.named("generateJavaScript")) {
            into("js")
        }
        into(layout.buildDirectory.dir("site"))
    }

tasks.named("build") {
    dependsOn(assembleSite)
}

spotless {
    java {
        googleJavaFormat()
    }
    kotlinGradle {
        ktlint()
    }
}
