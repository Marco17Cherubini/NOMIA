plugins {
    id("nomia.multiplatform")
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(projects.shared.core.common)
        api(projects.shared.engines.inventory)
    }
}
