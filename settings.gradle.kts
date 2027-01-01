pluginManagement {
	repositories {
		maven {
			name = "Fabric"
			url = uri("https://maven.fabricmc.net/")
		}
		mavenCentral()
		gradlePluginPortal()
	}

	plugins {
		id("net.fabricmc.fabric-loom") version providers.gradleProperty("loom_version")
		id("net.neoforged.moddev") version providers.gradleProperty("moddev_version")
	}
}

rootProject.name = "isotopia"

includeBuild("build-logic")
// expects a kroklib checkout next to this one
includeBuild("../kroklib")
include("common")
include("fabric")
include("neoforge")
