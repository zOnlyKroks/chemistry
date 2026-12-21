plugins {
	`java-library`
	`maven-publish`
}

val modId = providers.gradleProperty("mod_id").get()
val minecraftVersion = providers.gradleProperty("minecraft_version").get()

base {
	archivesName = "$modId-${project.name}-$minecraftVersion"
}

java {
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
	options.encoding = "UTF-8"
}

tasks.withType<Jar>().configureEach {
	val suffix = modId
	from(rootProject.file("LICENSE")) {
		rename { "${it}_$suffix" }
	}
}

// lets Gradle pick the right variant of libraries that publish one per loader
val loaderAttribute = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)
val loaderName = project.name

listOf("apiElements", "runtimeElements", "sourcesElements").forEach { variant ->
	configurations.named(variant) {
		attributes { attribute(loaderAttribute, loaderName) }
	}
}

sourceSets.configureEach {
	listOf(compileClasspathConfigurationName, runtimeClasspathConfigurationName).forEach { variant ->
		configurations.named(variant) {
			attributes { attribute(loaderAttribute, loaderName) }
		}
	}
}

publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			artifactId = base.archivesName.get()
			from(components["java"])
		}
	}
}
