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
		register("isotopia") {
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
		outputDirectory = rootProject.file("common/src/main/generated")
		addToResources = false
		client = true
		modId = "isotopia"
	}

	// ./gradlew runClientGameTest
	configureTests {
		createSourceSet = true
		modId = "isotopia-gametest"
		enableGameTests = false
		enableClientGameTests = true
		eula = true
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")

	implementation("de.zonlykroks.kroklib:kroklib-fabric:${providers.gradleProperty("kroklib_version").get()}")
	include("de.zonlykroks.kroklib:kroklib-fabric:${providers.gradleProperty("kroklib_version").get()}")

	implementation("teamreborn:energy:${providers.gradleProperty("energy_version").get()}")
	include("teamreborn:energy:${providers.gradleProperty("energy_version").get()}")

	implementation("maven.modrinth:modonomicon:${providers.gradleProperty("modonomicon_fabric").get()}")

	add("clientCompileOnly", project(":common", "commonClientClasses"))

	// optional at runtime
	add("clientCompileOnly", "maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}-fabric")
	localRuntime("maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}-fabric")
}

tasks.named<JavaCompile>("compileClientJava") {
	source(configurations.named("commonClientJava"))
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}
