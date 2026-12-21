plugins {
	id("multiloader-loader")
	id("net.fabricmc.fabric-loom")
}

repositories {
	maven {
		name = "Modrinth"
		url = uri("https://api.modrinth.com/maven")
		content {
			includeGroup("maven.modrinth")
		}
	}
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("chemistry") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}

	// keep using the run folder in the project root
	runs.matching { it.name == "client" || it.name == "server" }.configureEach {
		runDir = "../run"
	}
}

fabricApi {
	configureDataGeneration {
		client = true
		modId = "chemistry"
	}

	// ./gradlew runClientGameTest
	configureTests {
		createSourceSet = true
		modId = "chemistry-gametest"
		enableGameTests = false
		enableClientGameTests = true
		eula = true
	}
}

// Modonomicon publishes its 26.4 jars only as GitHub release assets, so fetch the jar once and keep it
fun modonomiconJar(): File {
	val version = providers.gradleProperty("modonomicon_version").get()
	val name = "modonomicon-26.4-fabric-$version.jar"
	val jar = rootProject.layout.projectDirectory.file(".gradle/modonomicon/$name").asFile
	if (!jar.exists()) {
		jar.parentFile.mkdirs()
		val part = File(jar.path + ".part")
		uri("https://github.com/klikli-dev/modonomicon/releases/download/release/v26.4-$version/$name")
			.toURL().openStream().use { input -> part.outputStream().use { input.copyTo(it) } }
		check(part.renameTo(jar)) { "Could not move $part to $jar" }
	}
	return jar
}

dependencies {
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")

	implementation("teamreborn:energy:${providers.gradleProperty("energy_version").get()}")
	include("teamreborn:energy:${providers.gradleProperty("energy_version").get()}")

	implementation(files(modonomiconJar()))

	// optional at runtime
	add("clientCompileOnly", "maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}-fabric")
	localRuntime("maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}-fabric")
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}
