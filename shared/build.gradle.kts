plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqldelight)
    alias (libs.plugins.kotlinSerialization)
}

kotlin {
    jvm()
    
    
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.sqldelight.driver.jvm)
            implementation(libs.sqldelight.coroutines.jvm)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.openpdf)
            implementation(libs.markdown.renderer)
            implementation(libs.markdown.renderer.m3)
            // SQLite embebido: versión explícita >= 3.50.2 (CVE-2025-6965) por encima
            // de la que trae el driver de SQLDelight.
            implementation(libs.sqlite.jdbc)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.turbine)
        }
    }
    sqldelight {
        databases {
            create("K34ToolboxDatabase") {
                packageName.set("com.k34.toolbox.core.db")
                // Esquema base de la 1.0.0 = versión 1 (databases/1.db). Todo cambio
                // posterior de tablas necesita un archivo N.sqm junto a las .sq; la BD
                // de referencia la genera :shared:generateCommonMainK34ToolboxDatabaseSchema
                // y verifyMigrations comprueba que 1.db + migraciones == esquema actual.
                schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
                verifyMigrations.set(true)
            }
        }
    }
}

// Fija Implementation-Version en el manifest del jar de este modulo (shared-jvm.jar)
// desde gradle/libs.versions.toml (appVersion) -- AppVersion.kt (jvmMain) lo lee en
// runtime via Package.getImplementationVersion(), asi el numero mostrado en Ajustes >
// Acerca de nunca se desincroniza del packageVersion real del instalador de escritorio.
tasks.named<Jar>("jvmJar") {
    manifest {
        attributes("Implementation-Version" to libs.versions.appVersion.get())
    }
}
// La verificación de migraciones de SQLDelight cuelga de `check`; se encadena
// también a jvmTest para que el comando habitual (:shared:jvmTest) la ejecute.
tasks.named("jvmTest") {
    dependsOn("verifySqlDelightMigration")
}
