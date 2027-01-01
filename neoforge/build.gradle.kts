plugins {
	id("multiloader-loader")
	id("net.neoforged.moddev")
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

val gametest = sourceSets.create("gametest") {
	compileClasspath += sourceSets.main.get().output
	runtimeClasspath += sourceSets.main.get().output
}

configurations.named("gametestImplementation") {
	extendsFrom(configurations.implementation.get())
}
configurations.named("gametestRuntimeOnly") {
	extendsFrom(configurations.runtimeOnly.get())
}

neoForge {
	version = providers.gradleProperty("neoforge_version").get()

	runs {
		register("client") {
			client()
			gameDirectory = file("run")
		}
		// ./gradlew :neoforge:runGameTestServer
		register("gameTestServer") {
			type = "gameTestServer"
			gameDirectory = file("run/gametest")
			sourceSet = gametest
			// modonomicon's own tests need structures we don't have
			programArguments.addAll("--tests", "isotopia:*")
		}
		register("server") {
			server()
			gameDirectory = file("run/server")
			programArgument("--nogui")
		}
	}

	mods {
		register("isotopia") {
			sourceSet(sourceSets.main.get())
			sourceSet(gametest)
		}
	}

	addModdingDependenciesTo(gametest)
}

dependencies {
	compileOnly(project(":common", "commonClientClasses"))

	implementation("de.zonlykroks.kroklib:kroklib-neoforge:${providers.gradleProperty("kroklib_version").get()}")
	jarJar("de.zonlykroks.kroklib:kroklib-neoforge:[${providers.gradleProperty("kroklib_version").get()},2.0)")

	implementation("maven.modrinth:modonomicon:${providers.gradleProperty("modonomicon_neoforge").get()}")

	// optional at runtime
	compileOnly("maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}-neoforge")
	runtimeOnly("maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}-neoforge")
}

tasks.compileJava {
	source(configurations.named("commonClientJava"))
}

tasks.processResources {
	val properties = mapOf(
		"version" to version,
		"neoforge_version" to providers.gradleProperty("neoforge_version").get(),
		"modonomicon_version" to providers.gradleProperty("modonomicon_version").get(),
		"kroklib_version" to providers.gradleProperty("kroklib_version").get(),
	)
	inputs.properties(properties)

	filesMatching("META-INF/neoforge.mods.toml") {
		expand(properties)
	}
}
