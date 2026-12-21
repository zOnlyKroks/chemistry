plugins {
	id("net.fabricmc.fabric-loom")
	`maven-publish`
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
	val jar = layout.projectDirectory.file(".gradle/modonomicon/$name").asFile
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
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")

	implementation("teamreborn:energy:${providers.gradleProperty("energy_version").get()}")
	include("teamreborn:energy:${providers.gradleProperty("energy_version").get()}")

	implementation(files(modonomiconJar()))

	// optional at runtime
	add("clientCompileOnly", "maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}")
	localRuntime("maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}")
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}
