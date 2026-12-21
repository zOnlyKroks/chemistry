plugins {
	id("multiloader-common")
}

// common is compiled into each loader's jar from source
val commonJava = configurations.create("commonJava") {
	isCanBeConsumed = false
}
val commonResources = configurations.create("commonResources") {
	isCanBeConsumed = false
}

dependencies {
	compileOnly(project(":common")) {
		attributes {
			attribute(Attribute.of("io.github.mcgradleconventions.loader", String::class.java), "common")
		}
	}
	commonJava(project(":common", "commonJava"))
	commonResources(project(":common", "commonResources"))
}

tasks.named<JavaCompile>("compileJava") {
	source(commonJava)
}

tasks.named<ProcessResources>("processResources") {
	from(commonResources)
}

tasks.named<Jar>("sourcesJar") {
	from(commonJava)
	from(commonResources)
}
