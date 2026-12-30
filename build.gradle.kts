import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

// versions
// https://parchmentmc.org/docs/getting-started
val parchmentVersion = "2024.11.17"
// https://fabricmc.net/develop/
val minecraftVersion = "1.21.1"
val loaderVersion = "0.16.10"
val fapiVersion = "0.116.1+1.21.1"

// in-house dependencies
val flywheelVersion = "1.0.6"
val ponderVersion = "1.0.69"
val registrateVersion = "1.3.77-MC1.21.1"

// external dependencies
val configApiVersion = "21.1.3"
val nightConfigVersion =  "3.6.3"
val jsr305Version = "3.0.2"
val portingLibVersion = "3.1.0-beta.54+1.21.1"
val portingLibModuleOverrides = mapOf(
    "transfer" to "3.1.0-beta.65+1.21.1"
)
fun portingLibVersionFor(module: String): String = portingLibModuleOverrides[module] ?: portingLibVersion
val portingLibTagsModVersion = "3.0"

// compat
// https://modrinth.com/mod/cc-tweaked/versions
val ccVersion = "1.115.1"
// for CC - https://modrinth.com/mod/cloth-config/versions
val clothVersion = "15.0.140+fabric"
// https://modrinth.com/mod/jei/versions
val jeiVersion = "19.21.0.247"
// https://modrinth.com/mod/rei/versions
val reiVersion = "16.0.799"
// https://modrinth.com/mod/emi/versions
val emiVersion = "1.1.20+1.21.1"
// https://modrinth.com/mod/botania
val botaniaVersion = "1.19.2-436-FABRIC"
// https://modrinth.com/mod/modmenu/versions
val modmenuVersion = "11.0.3"
// https://modrinth.com/mod/sandwichable/versions
val sandwichableVersion = "1.3.1+1.20.1"
// https://modrinth.com/mod/sodium
val sodiumVersion = "mc1.21.1-0.6.9-fabric"
// https://github.com/emilyploszaj/trinkets/releases/
val trinketsVersion = "3.10.0"
// for Trinkets - https://modrinth.com/mod/cardinal-components-api/versions
val ccaVersion = "6.1.2"
// https://modrinth.com/mod/journeymap
val jmVersion = "1.21.1-6.0.0-beta.39+fabric"
// check the jm jar, it's JiJ
// https://modrinth.com/mod/xaeros-world-map
val xaeroWorldMapVersion = "fabric-1.21.1-1.47.0"

// dev stuff
val ccRuntime = false
val recipeViewer = "emi" // jei, rei, or emi

plugins {
    id("fabric-loom") version "1.10.+"
}

version = "6.0.10.0+mc$minecraftVersion"
group = "com.simibubi.create"
base.archivesName = "create-fabric-$minecraftVersion"

repositories {
    maven("https://maven.parchmentmc.org") // Parchment
    maven("https://maven.fabricmc.net") // FAPI, Loader
    maven("https://maven.createmod.net") // Ponder, Flywheel
    maven("https://mvn.devos.one/snapshots") // Registrate, Forge Tags, Milk Lib
    maven("https://raw.githubusercontent.com/Fuzss/modresources/main/maven") // Forge Config API Port
    maven("https://maven.shedaniel.me") // REI and deps
    maven("https://api.modrinth.com/maven") { // LazyDFU, Sodium, Sandwichable
        content { includeGroupAndSubgroups("maven.modrinth") }
    }
    maven("https://maven.terraformersmc.com") // Mod Menu, Trinkets
    maven("https://maven.squiddev.cc") // CC:T
    maven("https://modmaven.dev") // Botania
    maven("https://maven.jamieswhiteshirt.com/libs-release") { // Reach Entity Attributes
        content { includeGroup("com.jamieswhiteshirt") }
    }
    maven("https://maven.ladysnake.org/releases") // CCA, for Trinkets
    maven("https://maven.ftb.dev/releases") // FTB
    maven("https://maven.architectury.dev") // Architectury API
    maven("https://jm.gserv.me/repository/maven-public/") // Journey map
}

val ponder = file("Ponder")

dependencies {
    // setup
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(loom.layered {
        officialMojangMappings()
        parchment("org.parchmentmc.data:parchment-$minecraftVersion:$parchmentVersion@zip")
    })
    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")

    // dependencies
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fapiVersion")

    modApi(include("com.tterrag.registrate_fabric:Registrate:$registrateVersion")!!)

    modApi(include("com.electronwill.night-config:core:$nightConfigVersion")!!)
    modApi(include("com.electronwill.night-config:toml:$nightConfigVersion")!!)
    modApi(include("fuzs.forgeconfigapiport:forgeconfigapiport-fabric:$configApiVersion")!!)
    modApi(include("dev.engine-room.flywheel:flywheel-fabric-$minecraftVersion:$flywheelVersion")!!)
    api(include("com.google.code.findbugs:jsr305:$jsr305Version")!!)
    listOf(
        "accessors",
        "asm",
        "attributes",
        "base",
        "blocks",
        "brewing",
        "client_events",
        "common",
        "conditions",
        "config",
        "core",
        "data",
        "entity",
        "extensions",
        "fluids",
        "gui_utils",
        "item_abilities",
        "lazy_registration",
        "level_events",
        "mixin_extensions",
        "model_loader",
        "models",
        "obj_loader",
        "render_types",
        "tags",
        "transfer"
    ).forEach { module ->
        modImplementation(include("io.github.fabricators_of_create.Porting-Lib:$module:${portingLibVersionFor(module)}")!!)
    }

    if (ponder.exists()) {
        implementation("net.createmod.ponder:Ponder-Fabric-$minecraftVersion:$ponderVersion") { isTransitive = false }
        implementation("net.createmod.ponder:Ponder-Common-$minecraftVersion:$ponderVersion")
    } else {
        modRuntimeOnly(include("net.createmod.ponder:Ponder-Fabric-$minecraftVersion:$ponderVersion")!!)
        modCompileOnly("net.createmod.ponder:Ponder-Fabric-$minecraftVersion:$ponderVersion") {
            exclude(group = "io.github.fabricators_of_create.Porting-Lib")
        }
    }

    // compat
    modCompileOnly("cc.tweaked:cc-tweaked-$minecraftVersion-fabric-api:$ccVersion")

    modCompileOnly("vazkii.botania:Botania:$botaniaVersion") { isTransitive = false }
    modCompileOnly("com.terraformersmc:modmenu:$modmenuVersion")
    modCompileOnly("maven.modrinth:sandwichable:$sandwichableVersion")
    modCompileOnly("maven.modrinth:sodium:$sodiumVersion")

    modCompileOnly("dev.emi:trinkets:$trinketsVersion")
    // for Trinkets
    modCompileOnly("dev.onyxstudios.cardinal-components-api:cardinal-components-base:$ccaVersion")
    modCompileOnly("dev.onyxstudios.cardinal-components-api:cardinal-components-entity:$ccaVersion")

    // FIXME - Use gradle.properties for these versions, make change to concealed for this
    modCompileOnly("dev.architectury:architectury-fabric:13.0.6")
    modCompileOnly("dev.ftb.mods:ftb-chunks-fabric:2001.3.1")
    modCompileOnly("dev.ftb.mods:ftb-teams-fabric:2001.3.0")
    modCompileOnly("dev.ftb.mods:ftb-library-fabric:2001.2.4")

    modCompileOnly("maven.modrinth:journeymap:$jmVersion")
    modCompileOnly("maven.modrinth:xaeros-world-map:$xaeroWorldMapVersion")

    // EMI
    modCompileOnly("dev.emi:emi-fabric:$emiVersion:api") { isTransitive = false }
    // JEI
    modCompileOnly("mezz.jei:jei-$minecraftVersion-fabric:$jeiVersion") { isTransitive = false }
    // REI
    modCompileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:$reiVersion")
    modCompileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-fabric:$reiVersion")

    when (recipeViewer) {
        "jei" -> modLocalRuntime("mezz.jei:jei-$minecraftVersion-fabric:$jeiVersion")
        "rei" -> modLocalRuntime("me.shedaniel:RoughlyEnoughItems-fabric:$reiVersion")
        "emi" -> modLocalRuntime("dev.emi:emi-fabric:$emiVersion")
    }

    // dev env
    modLocalRuntime("com.terraformersmc:modmenu:$modmenuVersion")
    modLocalRuntime("dev.emi:trinkets:$trinketsVersion") { isTransitive = false }
    // for Trinkets
    modLocalRuntime("dev.onyxstudios.cardinal-components-api:cardinal-components-base:$ccaVersion")
    modLocalRuntime("dev.onyxstudios.cardinal-components-api:cardinal-components-entity:$ccaVersion")
    if (ccRuntime) {
        modLocalRuntime("cc.tweaked:cc-tweaked-$minecraftVersion-fabric:$ccVersion")
        modLocalRuntime("maven.modrinth:cloth-config:$clothVersion")
    }
    // have deprecated modules present at runtime only
    modLocalRuntime("net.fabricmc.fabric-api:fabric-api-deprecated:$fapiVersion")
}

configurations.configureEach {
    exclude(group = "io.github.fabricators_of_create.Porting-Lib", module = "gametest")
    resolutionStrategy.eachDependency {
        if (requested.group == "io.github.fabricators_of_create.Porting-Lib") {
            useVersion(portingLibVersionFor(requested.name))
        }
    }
}

sourceSets.named("main") {
    resources {
        srcDir("src/generated/resources")
        exclude(".cache/")
    }
}

loom {
    accessWidenerPath = file("src/main/resources/create.accesswidener")

    runs {
        register("datagen") {
            client()
            name("Data Generation")
            vmArg("-Dfabric-api.datagen")
            vmArg("-Dfabric-api.datagen.output-dir=${file("src/generated/resources")}")
            vmArg("-Dfabric-api.datagen.modid=create")
            vmArg("-Dporting_lib.datagen.existing_resources=${file("src/main/resources")}")
            vmArg("-Dporting_lib.datagen.existing-mod=create")
        }

        register("gametestServer") {
            server()
            name("Headlesss GameTests")
            ideConfigGenerated(false) // this run is for CI
            vmArg("-Dfabric-api.gametest")
            vmArg("-Dfabric-api.gametest.report-file=${layout.buildDirectory.get().asFile}/junit.xml")
            runDir("run/gametest")
        }

        named("server") {
            runDir("run/server")
        }

        configureEach {
            vmArg("-XX:+AllowEnhancedClassRedefinition")
            vmArg("-XX:+IgnoreUnrecognizedVMOptions")
            property("mixin.debug.export", "true")
        }
    }
}

configurations {
    // this avoids remapping ponder when it's local
    named("runtimeClasspath") {
        attributes {
            attribute(Attribute.of("create.marker", String::class.java), "h")
        }
    }
}

tasks.named<ProcessResources>("processResources") {
    exclude("**/*.bbmodel", "**/*.lnk")

    val properties: MutableMap<String, Any> = mutableMapOf(
        "version" to version,
        "minecraft_version" to minecraftVersion,
        "loader_version" to loaderVersion,
        "fabric_version" to fapiVersion,
        "forge_config_version" to configApiVersion,
        "port_lib_accessors_version" to portingLibVersionFor("accessors"),
        "port_lib_base_version" to portingLibVersionFor("base"),
        "port_lib_entity_version" to portingLibVersionFor("entity"),
        "port_lib_extensions_version" to portingLibVersionFor("extensions"),
        "port_lib_obj_loader_version" to portingLibVersionFor("obj_loader"),
        "port_lib_tags_version" to portingLibTagsModVersion,
        "port_lib_transfer_version" to portingLibVersionFor("transfer"),
        "port_lib_models_version" to portingLibVersionFor("models"),
        "port_lib_client_events_version" to portingLibVersionFor("client_events")
    )

    inputs.properties(properties)

    filesMatching("fabric.mod.json") {
        expand(properties)
    }
}

java {
    withSourcesJar()
}

tasks.named<JavaCompile>("compileJava") {
    options.compilerArgs.add("-Xmaxerrs")
    options.compilerArgs.add("10000")
}

// Bundled dependency adjustments for the distributable jar:
// - Flywheel is client-only upstream, but Create's common code references its API classes on
//   dedicated servers, so expose the nested Flywheel jar in all environments.
// - Porting Lib's unused nested GameTest module ships a test structure at a path Fabric's GameTest
//   API cannot load; strip it so production GameTest runs only execute Create's tests.
// - Porting Lib Entity 3.1.0-beta.54's EffectRenderingInventoryScreenMixin was ported with its
//   renderer hooks commented out, leaving its shared LocalRef<Boolean> unset and crashing when an
//   inventory with status effects renders. Drop the dead mixin from the bundled config.
// - Porting Lib Base's Frex EntityBlockRenderContextMixin targets a class that no longer exists in
//   the bundled Flywheel, producing unresolved-target warnings. Drop that dead mixin too.
@Suppress("UNCHECKED_CAST")
fun patchBundledJarBytes(jarBytes: ByteArray): Pair<ByteArray, Boolean> {
    val input = ZipInputStream(ByteArrayInputStream(jarBytes))
    val output = ByteArrayOutputStream()
    val zipOutput = ZipOutputStream(output)
    var changed = false
    try {
        var entry: ZipEntry? = input.nextEntry
        while (entry != null) {
            val entryName = entry.name
            val data = if (entry.isDirectory) ByteArray(0) else input.readBytes()
            if (entryName.startsWith("META-INF/jars/") && entryName.endsWith(".jar") &&
                entryName.substringAfterLast('/').contains("porting_lib_gametest")) {
                changed = true
                entry = input.nextEntry
                continue
            }
            var patched = data
            if (entryName == "fabric.mod.json") {
                val metadata = JsonSlurper().parseText(data.toString(Charsets.UTF_8)) as MutableMap<String, Any?>
                var metadataChanged = false
                if (metadata["id"] == "flywheel" && metadata["environment"] != "*") {
                    metadata["environment"] = "*"
                    metadataChanged = true
                }
                val jars = metadata["jars"]
                if (jars is List<*>) {
                    val filtered = jars.filter { item ->
                        val file = (item as? Map<*, *>)?.get("file") as? String
                        val keep = file == null || !file.substringAfterLast('/').contains("porting_lib_gametest")
                        if (!keep) metadataChanged = true
                        keep
                    }
                    if (filtered.size != jars.size) {
                        metadata["jars"] = filtered
                    }
                }
                if (metadataChanged) {
                    patched = JsonOutput.prettyPrint(JsonOutput.toJson(metadata)).toByteArray(Charsets.UTF_8)
                    changed = true
                }
            } else if (entryName == "porting_lib_entity.mixins.json") {
                val mixinConfig = JsonSlurper().parseText(data.toString(Charsets.UTF_8)) as MutableMap<String, Any?>
                val clientMixins = mixinConfig["client"] as? MutableList<Any?>
                if (clientMixins != null && clientMixins.remove("client.EffectRenderingInventoryScreenMixin")) {
                    patched = JsonOutput.prettyPrint(JsonOutput.toJson(mixinConfig)).toByteArray(Charsets.UTF_8)
                    changed = true
                }
            } else if (entryName == "porting_lib_base.mixins.json") {
                val mixinConfig = JsonSlurper().parseText(data.toString(Charsets.UTF_8)) as MutableMap<String, Any?>
                val clientMixins = mixinConfig["client"] as? MutableList<Any?>
                if (clientMixins != null && clientMixins.remove("client.frex.EntityBlockRenderContextMixin")) {
                    patched = JsonOutput.prettyPrint(JsonOutput.toJson(mixinConfig)).toByteArray(Charsets.UTF_8)
                    changed = true
                }
            } else if (entryName.startsWith("META-INF/jars/") && entryName.endsWith(".jar")) {
                val (nestedPatched, nestedChanged) = patchBundledJarBytes(patched)
                if (nestedChanged) {
                    patched = nestedPatched
                    changed = true
                }
            }
            val newEntry = ZipEntry(entryName)
            newEntry.time = entry.time
            newEntry.comment = entry.comment
            zipOutput.putNextEntry(newEntry)
            if (patched.isNotEmpty()) zipOutput.write(patched)
            zipOutput.closeEntry()
            entry = input.nextEntry
        }
    } finally {
        zipOutput.close()
        input.close()
    }
    return (if (changed) output.toByteArray() else jarBytes) to changed
}

fun patchBundledJar(jarFile: File) {
    val tempFile = File(jarFile.parentFile, "${jarFile.name}.patch.tmp")
    var changed = false
    ZipFile(jarFile).use { zip ->
        ZipOutputStream(tempFile.outputStream().buffered()).use { zipOutput ->
            for (entry in zip.entries()) {
                val data = if (entry.isDirectory) ByteArray(0) else zip.getInputStream(entry).readBytes()
                var patched = data
                if (entry.name.startsWith("META-INF/jars/") && entry.name.endsWith(".jar")) {
                    val (nestedPatched, nestedChanged) = patchBundledJarBytes(patched)
                    if (nestedChanged) {
                        patched = nestedPatched
                        changed = true
                    }
                }
                val newEntry = ZipEntry(entry.name)
                newEntry.time = entry.time
                newEntry.comment = entry.comment
                zipOutput.putNextEntry(newEntry)
                if (patched.isNotEmpty()) zipOutput.write(patched)
                zipOutput.closeEntry()
            }
        }
    }
    if (changed) {
        Files.move(tempFile.toPath(), jarFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
    } else {
        tempFile.delete()
    }
}

tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    doLast {
        patchBundledJar(archiveFile.get().asFile)
    }
}
