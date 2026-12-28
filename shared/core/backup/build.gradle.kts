plugins {
    id("nomia.multiplatform")
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(projects.shared.core.security)
        implementation(libs.cryptography.core)
    }
}
