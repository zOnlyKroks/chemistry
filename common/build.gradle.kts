plugins {
	id("multiloader-common")
	id("net.neoforged.moddev")
}

neoForge {
	neoFormVersion = providers.gradleProperty("neo_form_version").get()
}

val commonJava = configurations.create("commonJava") {
	isCanBeResolved = false
}
val commonResources = configurations.create("commonResources") {
	isCanBeResolved = false
}

artifacts {
	add(commonJava.name, file("src/main/java"))
	add(commonResources.name, file("src/main/resources"))
}
