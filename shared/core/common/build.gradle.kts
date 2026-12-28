plugins {
    id("nomia.multiplatform")
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(libs.kotlinx.datetime)
    }
}
