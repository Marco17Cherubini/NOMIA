plugins {
    id("nomia.multiplatform.android")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.sqldelight)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.shared.core.backup)
            api(projects.shared.features.documents)
            api(projects.shared.features.finance)
            api(projects.shared.features.food)
            api(projects.shared.features.workspace)
            api(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.driver.android)
            implementation(libs.sqlcipher.android)
            implementation(libs.androidx.sqlite)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.driver.native)
        }
        jvmTest.dependencies {
            // SQLite3 Multiple Ciphers in SQLCipher 4 mode; the regular driver has no encryption.
            implementation(libs.sqldelight.driver.sqlite.get().toString()) {
                exclude(group = "org.xerial", module = "sqlite-jdbc")
            }
            implementation(libs.sqlite.jdbc.crypt)
        }
    }
}

sqldelight {
    databases {
        create("NomiaDatabase") {
            packageName = "nomia.data.db"
            dialect(libs.sqldelight.dialect)
            // One schema file per released version; migrations are verified against them.
            schemaOutputDirectory = file("src/commonMain/sqldelight/databases")
            verifyMigrations = true
        }
    }
}
