import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Shared conventions of every multiplatform module.
//
// The JVM target serves three purposes: Android consumes it for modules without
// Android-specific code, and it runs the common tests quickly on any machine.
plugins {
    kotlin("multiplatform")
    id("org.jlleitschuh.gradle.ktlint")
}

kotlin {
    jvm {
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
    }
    iosArm64()
    iosSimulatorArm64()

    compilerOptions { allWarningsAsErrors = true }

    sourceSets.commonTest.dependencies {
        implementation(kotlin("test"))
    }
}

tasks.withType<JavaCompile>().configureEach { options.release = 17 }

ktlint {
    version = "1.8.0"
    filter { exclude { "/build/" in it.file.invariantSeparatorsPath } }
}

// Requirement X01: a feature cannot see another feature or the database, so it cannot change data it does not own.
// The interface does not see the database either.
val allowedDependencies =
    when {
        path.startsWith(":shared:features:") -> listOf(":shared:core:common", ":shared:engines:")
        path.startsWith(":shared:engines:") -> listOf(":shared:core:common")
        path == ":shared:app" -> listOf(":shared:core:common", ":shared:features:")
        else -> null
    }
if (allowedDependencies != null) {
    // On macOS the Kotlin plugin lists every project in its Swift package metadata; no code is compiled against it.
    configurations.matching { !it.name.startsWith("swiftPMDependencies") }.configureEach {
        dependencies.withType<ProjectDependency>().configureEach {
            val target = path
            check(target == project.path || allowedDependencies.any(target::startsWith)) {
                "Module boundary violated: ${project.path} must not depend on $target (see docs/architecture/overview.md)"
            }
        }
    }
}
