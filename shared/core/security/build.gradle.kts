plugins {
    id("nomia.multiplatform.android")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.okio)
            implementation(libs.cryptography.core)
            implementation(libs.cryptography.provider.optimal)
        }
        commonTest.dependencies {
            implementation(libs.okio.fakefilesystem)
        }
    }
}
