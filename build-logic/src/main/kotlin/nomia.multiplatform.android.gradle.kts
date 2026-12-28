// For the few multiplatform modules that contain Android-specific code.
plugins {
    id("nomia.multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

val catalog = the<VersionCatalogsExtension>().named("libs")

fun androidVersion(name: String) = catalog.findVersion("android-$name").get().requiredVersion.toInt()

kotlin {
    android {
        namespace = "nomia" + path.removePrefix(":shared").replace(':', '.').replace(".core", "")
        compileSdk = androidVersion("compileSdk")
        minSdk = androidVersion("minSdk")
    }
}
