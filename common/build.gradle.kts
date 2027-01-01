plugins {
	id("multiloader-common")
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

val client = sourceSets.create("client") {
	compileClasspath += sourceSets.main.get().output
}

neoForge {
	neoFormVersion = providers.gradleProperty("neo_form_version").get()
	addModdingDependenciesTo(client)
	accessTransformers.from(file("accesstransformer.cfg"))
}

dependencies {
	compileOnly("de.zonlykroks.kroklib:kroklib-common:${providers.gradleProperty("kroklib_version").get()}")
	add("clientCompileOnly", "de.zonlykroks.kroklib:kroklib-common:${providers.gradleProperty("kroklib_version").get()}")
	compileOnly("maven.modrinth:modonomicon:${providers.gradleProperty("modonomicon_neoforge").get()}")
	add("clientCompileOnly", "maven.modrinth:rrv:${providers.gradleProperty("rrv_version").get()}-neoforge")
}

val clientJar = tasks.register<Jar>("clientJar") {
	archiveClassifier = "client"
	from(client.output)
}

fun consumable(name: String) = configurations.create(name) {
	isCanBeResolved = false
}

artifacts {
	add(consumable("commonJava").name, file("src/main/java"))
	add(consumable("commonClientJava").name, file("src/client/java"))
	add(consumable("commonClientClasses").name, clientJar)
	val resources = consumable("commonResources").name
	add(resources, file("src/main/resources"))
	add(resources, file("src/main/generated"))
}
