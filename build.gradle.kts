import java.util.zip.ZipFile

plugins {
    `java-library`
    id("net.neoforged.moddev") version "2.0.147"
}

stonecutter {
    const("neoforge", true)
    const("forge", false)
}

version = "${property("mod_version")}+${stonecutter.current.version}"
group = property("mod_group") as String
base.archivesName.set("townstead")

java.toolchain.languageVersion.set(JavaLanguageVersion.of(21))

neoForge {
    version = property("neoforge_version").toString()

    runs {
        register("client") {
            client()
            gameDirectory = rootProject.file("run")
            // ModDev keeps ordinary implementation dependencies outside FML's game layer.
            // Put the embedded Chronicles backend on that layer for development launches too.
            additionalRuntimeClasspathConfiguration.dependencies.add(
                project.dependencies.create("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")
            )
            additionalRuntimeClasspathConfiguration.dependencies.add(
                project.dependencies.create("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")
            )
            additionalRuntimeClasspathConfiguration.dependencies.add(
                project.dependencies.create("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")
            )
        }
        register("server") {
            server()
            gameDirectory = rootProject.file("run")
            additionalRuntimeClasspathConfiguration.dependencies.add(
                project.dependencies.create("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")
            )
            additionalRuntimeClasspathConfiguration.dependencies.add(
                project.dependencies.create("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")
            )
            additionalRuntimeClasspathConfiguration.dependencies.add(
                project.dependencies.create("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")
            )
        }
    }

    mods {
        register(property("mod_id") as String) {
            sourceSet(sourceSets.main.get())
        }
    }
}

repositories {
    maven { url = uri("https://maven.blamejared.com") }
    // Iron's Spells publishes an API-only artifact for addons. Their licence is All Rights
    // Reserved with an explicit carve-out: "Write your own code that uses this code as a
    // dependency (such as addons or datapacks)." Nothing of theirs ships in our jar.
    maven { url = uri("https://code.redspace.io/releases") }
    // Curios API, for the optional wearables integration (villager Curios slots and screen).
    maven {
        url = uri("https://www.cursemaven.com")
        content { includeGroup("curse.maven") }
    }
    // EMI and REI plugin APIs (runtime optional; each plugin class is only loaded by its viewer's scan).
    maven { url = uri("https://maven.terraformersmc.com/releases") }
    maven { url = uri("https://maven.shedaniel.me") }
    maven { url = uri("https://maven.architectury.dev") }
    mavenCentral()
}

val mcaVersion = providers.gradleProperty("mca_version").get()
val mcaDevelopmentVersion = providers.gradleProperty("mca_development_version").get()
val mcaJarVersion = providers.gradleProperty("mca_jar_version").get()
val mcaJar = rootProject.file("libs/mca-neoforge-$mcaJarVersion.jar")

dependencies {
    // Townstead compiles against the current MCA snapshot. verifyMcaDependency checks that the
    // local jar still declares the supported snapshot version before Java compilation.
    compileOnly(files(mcaJar))
    // Bit of a Mess (runtime optional): compat.mess only touches it when it's installed.
    compileOnly(files(rootProject.file("libs/bitofamess-0.1.0+1.21.1.jar")))
    // Let's Talk (runtime optional): compat.letstalk gives its conversations talking faces, loaded
    // only when the mod is installed.
    compileOnly(files(rootProject.file("libs/letstalk-0.1.0+1.21.1.jar")))
    runtimeOnly(files(mcaJar))
    implementation(jarJar("io.github.llamalad7:mixinextras-neoforge:${property("mixin_extras_version")}")!!)
    // JEI plugin API (runtime optional; the plugin class is only loaded by JEI's scan)
    compileOnly("mezz.jei:jei-1.21.1-common-api:19.39.0.370")
    compileOnly("mezz.jei:jei-1.21.1-neoforge-api:19.39.0.370")
    compileOnly("dev.emi:emi-neoforge:1.1.24+1.21.1:api")
    compileOnly("me.shedaniel:RoughlyEnoughItems-api-neoforge:16.0.799") { isTransitive = false }
    compileOnly("dev.architectury:architectury-neoforge:13.0.8") { isTransitive = false }
    // Iron's Spells API, for reading what is actually in a quick-cast slot. compileOnly and
    // non-transitive: the bridge is guarded by ModList, so nothing here is required at runtime.
    compileOnly("io.redspace:irons_spellbooks:1.21.1-3.16.2:api") { isTransitive = false }
    // Curios (runtime optional): everything Curios-shaped lives in compat.curios behind ModCompat.
    compileOnly("curse.maven:curios-309927:6529130")
    // Jade plugin API (runtime optional; the plugin class is only loaded by Jade's scan)
    compileOnly("curse.maven:jade-324717:8591319")
    // Pure-Java Chronicle archive backend, embedded without SQLite's native binaries.
    implementation(jarJar("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")!!)
    // Ink runtime and compiler for villager stories; .ink files compile on datapack reload.
    implementation(jarJar("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")!!)
    implementation(jarJar("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")!!)
    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    // Pheno unit tests touch Minecraft types (ResourceLocation, GsonHelper); moddev keeps MC as a
    // non-transitive compileOnly, so surface the main compile classpath to the test classpath.
    testImplementation(files(sourceSets.main.get().compileClasspath))
}

// Tests that need the real CompoundTag/BlockPos/FriendlyByteBuf. src/test shadows those
// with stubs, so these run as a separate suite. `gradlew check` runs both.
testing {
    suites {
        val integrationTest by registering(JvmTestSuite::class) {
            useJUnitJupiter()
            dependencies {
                implementation(platform("org.junit:junit-bom:5.10.2"))
                implementation(files(sourceSets.main.get().compileClasspath))
                implementation(sourceSets.main.get().output)
                // en_us.json, which Language loads the first time a translatable is read.
                runtimeOnly(fileTree(layout.buildDirectory.dir("moddev/artifacts")) {
                    include("*client-extra*.jar")
                })
            }
            targets.all { testTask.configure { shouldRunAfter(tasks.test) } }
        }
    }
}
tasks.check { dependsOn(testing.suites.named("integrationTest")) }

// Offline Chronicles harness. Its own source set, kept off the test source set because
// that one shadows CompoundTag/BlockPos with stubs; the harness needs the real classes.
val sim by sourceSets.creating {
    java.setSrcDirs(listOf(rootProject.file("src/sim/java")))
    resources.setSrcDirs(emptyList<File>())
}

dependencies {
    "simImplementation"(files(sourceSets.main.get().compileClasspath))
    "simImplementation"(sourceSets.main.get().output)
    // Minecraft's own assets carry en_us.json, so the harness can print real item
    // names instead of guessing from ids. Absent on a clean checkout until moddev
    // has run, and the harness says so when it falls back.
    "simRuntimeOnly"(fileTree(layout.buildDirectory.dir("moddev/artifacts")) {
        include("*client-extra*.jar")
    })
}

// Only the active version registers it, so an unqualified `gradlew chronicleSim` runs
// once instead of once per Stonecutter version.
if (stonecutter.current.isActive) {
    tasks.register<JavaExec>("chronicleSim") {
        group = "verification"
        description = "Fabricate chronicles offline and print them (no Minecraft launch)."
        mainClass.set("com.aetherianartificer.townstead.chronicle.sim.ChronicleSimMain")
        classpath = sim.runtimeClasspath
        workingDir = rootProject.projectDir
    }
}

layout.buildDirectory.set(file("${rootProject.projectDir}/.cache/townstead-build-1.21.1-neoforge"))

// Top-level building types served only when a mod that provides their blocks is installed;
// their ids stay as they are. Providers live in ModCompat.
val conditionalTopLevelTypes = listOf("tailors_shop_l1", "tailors_shop_l2", "tailors_shop_l3", "mill")

tasks.withType<ProcessResources> {
    val replaceProperties = mapOf(
        "version" to project.version,
        "mca_version" to mcaVersion,
        "mca_development_version" to mcaDevelopmentVersion
    )
    inputs.properties(replaceProperties)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "META-INF/townstead-mca.properties")) {
        expand(replaceProperties)
    }
    exclude("META-INF/mods.toml")
    // Move compat building types to a non-loading location for conditional runtime loading
    eachFile {
        if (path.startsWith("data/mca/building_types/compat/") || conditionalTopLevelTypes.any { path == "data/mca/building_types/$it.json" }) {
            path = path.replace("data/mca/", "townstead_compat/")
        }
    }
    doLast {
        if (name != "processResources") return@doLast
        val compatRoot = destinationDir.resolve("townstead_compat/building_types")
        val index = destinationDir.resolve("townstead_compat/index.txt")
        val entries = if (compatRoot.isDirectory) compatRoot.walkTopDown()
            .filter { it.isFile && it.extension == "json" }
            .map { it.relativeTo(destinationDir.resolve("townstead_compat")).invariantSeparatorsPath }
            .sorted()
            .toList() else emptyList()
        index.parentFile.mkdirs()
        index.writeText(entries.joinToString("\n", postfix = if (entries.isEmpty()) "" else "\n"))
    }
}

val verifyMcaDependency by tasks.registering {
    group = "verification"
    description = "Verifies that Townstead is compiling against the supported MCA snapshot version."
    inputs.file(mcaJar)
    inputs.property("mcaDevelopmentVersion", mcaDevelopmentVersion)
    inputs.property("mcaVersion", mcaVersion)

    doLast {
        check(mcaJar.isFile) {
            "Missing pinned MCA dependency: ${mcaJar.absolutePath}"
        }

        val metadata = ZipFile(mcaJar).use { archive ->
            val entry = archive.getEntry("META-INF/neoforge.mods.toml")
                ?: error("Pinned MCA jar has no META-INF/neoforge.mods.toml")
            archive.getInputStream(entry).bufferedReader().use { it.readText() }
        }
        val declaredVersion = Regex("(?m)^version\\s*=\\s*\"([^\"]+)\"\\s*$")
            .find(metadata)?.groupValues?.get(1)
            ?: error("Pinned MCA jar does not declare a mod version")
        val expectedVersion = mcaDevelopmentVersion
        check(declaredVersion == expectedVersion || declaredVersion == mcaVersion) {
            "Pinned MCA jar declares $declaredVersion; expected $expectedVersion or $mcaVersion"
        }
    }
}

tasks.withType<JavaCompile> {
    dependsOn(verifyMcaDependency)
    options.encoding = "UTF-8"
}
tasks.withType<Test> {
    useJUnitPlatform()
    // ApiV1IsolationTest scans the compiled api/v1 classes for leaked internals.
    systemProperty("townstead.classes", sourceSets.main.get().output.classesDirs.asPath)
    systemProperty("townstead.mcaVersion", mcaVersion)
    systemProperty("townstead.mcaDevelopmentVersion", mcaDevelopmentVersion)
    // Transcript options given to Gradle with -D reach the test JVM.
    System.getProperties().stringPropertyNames().filter { it.startsWith("townstead.transcript.") }
        .forEach { systemProperty(it, System.getProperty(it)) }
}

// The public API alone, for third-party mods to compile against (compileOnly, never shipped).
tasks.register<Jar>("apiJar") {
    group = "build"
    description = "Packages only com.aetherianartificer.townstead.api.v1 for consumers to compile against."
    archiveBaseName.set("townstead-api")
    archiveClassifier.set("v1")
    from(sourceSets.main.get().output) { include("com/aetherianartificer/townstead/api/v1/**") }
    from(sourceSets.main.get().allSource) { include("com/aetherianartificer/townstead/api/v1/**") }
    dependsOn(tasks.named("classes"))
}
// Opt-in headless sizing tests. Test entities/resources never enter the distributable jar.
// Data pack check: -PpackCheck="<pack dir>;<pack dir>" -PpackCheckNamespaces=ns1,ns2 loads each pack's data/
// as a test mod and fails when a document of a checked namespace does not register. Report in
// .cache/pack-check/pack-check-report.txt. Run with: gradlew :1.21.1-neoforge:runPackCheck
if (providers.gradleProperty("packCheck").isPresent) {
    val packDirs = providers.gradleProperty("packCheck").get().split(";").filter { it.isNotBlank() }
    val packCheck by sourceSets.creating {
        java.setSrcDirs(listOf(rootProject.file("src/packCheck/java")))
        resources.setSrcDirs(listOf(rootProject.file("src/packCheck/resources")))
        packDirs.forEach { dir -> resources.srcDir(file(dir)).exclude("pack.mcmeta", "*.md", "*.zip", "*.png.mcmeta") }
        compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
    neoForge {
        mods {
            register("townstead_pack_check") { sourceSet(packCheck) }
        }
        runs {
            // A scripted scene on a real client: gradlew :1.21.1-neoforge:runBodyCheck -PpackCheck=... -PbodyCheckRoots=a:b,c:d@-100000
            // Report and screenshots land in .cache/body-check.
            register("bodyCheck") {
                client()
                sourceSet = packCheck
                gameDirectory = rootProject.file(".cache/body-check")
                systemProperty("townstead.bodyCheck", "true")
                systemProperty("townstead.bodyCheck.roots", providers.gradleProperty("bodyCheckRoots").getOrElse(""))
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")
                )
            }
            register("packCheck") {
                type = "gameTestServer"
                systemProperty("townstead.bodyTest.root", providers.gradleProperty("bodyTestRoot").getOrElse(""))
                systemProperty("townstead.bodyTest.part", providers.gradleProperty("bodyTestPart").getOrElse(""))
                systemProperty("townstead.bodyTest.meter", providers.gradleProperty("bodyTestMeter").getOrElse(""))
                sourceSet = packCheck
                gameDirectory = rootProject.file(".cache/pack-check")
                systemProperty("neoforge.enabledGameTestNamespaces", "townstead_pack_check")
                systemProperty("townstead.packCheck.namespaces",
                        providers.gradleProperty("packCheckNamespaces").getOrElse(""))
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")
                )
            }
        }
    }
}

if (providers.gradleProperty("bodySizeGameTests").isPresent) {
    val bodySizeGameTest by sourceSets.creating {
        java.setSrcDirs(listOf(rootProject.file("src/bodySizeGameTest/java")))
        resources.setSrcDirs(listOf(rootProject.file("src/bodySizeGameTest/resources")))
        compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
    neoForge {
        mods {
            register("townstead_size_tests") { sourceSet(bodySizeGameTest) }
        }
        runs {
            register("bodySizeGameTest") {
                type = "gameTestServer"
                sourceSet = bodySizeGameTest
                gameDirectory = rootProject.file(".cache/body-size-gametest")
                systemProperty("neoforge.enabledGameTestNamespaces", "townstead_size_tests")
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")
                )
            }
        }
    }
}

// Career skill check: every skill file must load with its power, and each converted tool must do
// what its text says. Never shipped. Run with: gradlew :1.21.1-neoforge:runSkillCheck -PskillCheck
if (providers.gradleProperty("skillCheck").isPresent) {
    val skillCheck by sourceSets.creating {
        java.setSrcDirs(listOf(rootProject.file("src/skillCheck/java")))
        resources.setSrcDirs(listOf(rootProject.file("src/skillCheck/resources")))
        compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
    neoForge {
        mods {
            register("townstead_skill_check") { sourceSet(skillCheck) }
        }
        runs {
            register("skillCheck") {
                type = "gameTestServer"
                sourceSet = skillCheck
                gameDirectory = rootProject.file(".cache/skill-check")
                systemProperty("neoforge.enabledGameTestNamespaces", "townstead_skill_check")
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")
                )
            }
            // The same skills on a real client, one scene and one screenshot each:
            // gradlew :1.21.1-neoforge:runSkillScene -PskillCheck. Pictures: .cache/skill-scene/screenshots.
            register("skillScene") {
                client()
                sourceSet = skillCheck
                gameDirectory = rootProject.file(".cache/skill-scene")
                systemProperty("townstead.scene", "true")
                programArguments.addAll("--width", "1600", "--height", "900")
                systemProperty("townstead.scene.only", providers.gradleProperty("scene").getOrElse(""))
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.h2database:h2-mvstore:${property("h2_mvstore_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink:${property("blade_ink_version")}")
                )
                additionalRuntimeClasspathConfiguration.dependencies.add(
                    project.dependencies.create("com.bladecoder.ink:blade-ink-compiler:${property("blade_ink_version")}")
                )
            }
        }
    }
}
