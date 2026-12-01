import com.github.jk1.license.render.InventoryMarkdownReportRenderer
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.licenseReport)
    alias(libs.plugins.cyclonedx)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.k34.toolbox.MainKt"

        nativeDistributions {
            // Solo escritorio: instaladores .dmg (macOS) y .msi (Windows), sin firmar.
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi)
            packageName = "K34 Toolbox"
            // Fuente unica en gradle/libs.versions.toml (appVersion) -- ver tambien
            // shared/build.gradle.kts, que fija el mismo valor en el manifest del jar
            // para que AppVersion.kt (shared/jvmMain) lo lea en runtime sin duplicarlo.
            packageVersion = libs.versions.appVersion.get()
            vendor = "K34 Software"
            copyright = "© 2026 K34 Software"
            description = "Calendario, notas, presupuestos y gastos en un solo programa local."
            licenseFile.set(rootProject.file("LICENSE"))

            // Requerido por el driver JDBC de SQLDelight (java.sql.DriverManager);
            // el runtime recortado de jlink no lo incluye por defecto.
            modules("java.sql")

            macOS {
                bundleID = "com.k34.toolbox"
                // Pendiente del logo definitivo (ver branding/README.md):
                 iconFile.set(project.file("icons/icon.icns"))
            }
            windows {
                menuGroup = "K34 Software"
                shortcut = true          // crea el acceso directo en el escritorio
                perUserInstall = true
                // NUNCA cambiar este UUID: Windows lo usa para reconocer que un .msi
                // nuevo es una actualización de la app instalada y no otra app distinta.
                upgradeUuid = "d819e0a9-223c-433f-81d6-0d59803bf24d"
                // Pendiente del logo definitivo (ver branding/README.md):
                iconFile.set(project.file("icons/icon.ico"))
            }
        }
    }
}
// Licencias de todo lo que viaja en la app (runtimeClasspath de desktopApp,
// que incluye :shared). Para regenerar el archivo de la raíz cuando cambien
// las dependencias: `./gradlew :desktopApp:updateThirdPartyLicenses`.
licenseReport {
    configurations = arrayOf("runtimeClasspath")
    renderers = arrayOf(InventoryMarkdownReportRenderer("THIRD_PARTY_LICENSES.md", "K34 Toolbox"))
}

// Copia el informe a THIRD_PARTY_LICENSES.md (raíz) sin la fecha ni los enlaces
// a archivos dentro de build/, y antepone los componentes que no son
// dependencias Maven (SQLite, runtime Java, iconos Feather).
tasks.register("updateThirdPartyLicenses") {
    dependsOn("generateLicenseReport")
    val report = layout.buildDirectory.file("reports/dependency-license/THIRD_PARTY_LICENSES.md")
    val target = rootProject.layout.projectDirectory.file("THIRD_PARTY_LICENSES.md")
    inputs.file(report)
    outputs.file(target)
    doLast {
        val body = report.get().asFile.readLines()
            .dropWhile { !it.startsWith("## Dependency License Report") }
            .drop(1)
            .filterNot { it.startsWith("_") && it.endsWith("_") }
            .filterNot { it.startsWith("> - **Embedded license files**") || it.startsWith("    - [") }
            .joinToString("\n")
        val header = """
            |# Licencias de terceros / Third-party licenses
            |
            |K34 Toolbox se distribuye bajo Apache-2.0 (ver `LICENSE` y `NOTICE`). El
            |instalador incluye además los componentes siguientes, cada uno bajo su
            |propia licencia.
            |
            |K34 Toolbox is distributed under Apache-2.0 (see `LICENSE` and `NOTICE`).
            |The installer also bundles the components below, each under its own license.
            |
            |## Componentes que no son dependencias Maven
            |
            |- **SQLite** (incluido en `org.xerial:sqlite-jdbc`): dominio público, https://sqlite.org/copyright.html
            |- **Runtime Java** (OpenJDK 21 recortado con jlink a los módulos que usa la app): GPLv2 con Classpath Exception; los avisos legales van dentro del instalador en `runtime/.../legal/`.
            |- **Feather Icons** (parte de los iconos de la interfaz): MIT, Copyright (c) 2013-2023 Cole Bemis. Texto en `licenses/feather-MIT.txt`.
            |
            |## Dependencias Maven (runtimeClasspath de `:desktopApp`)
            |
            |Generado con `./gradlew :desktopApp:updateThirdPartyLicenses` en la plataforma
            |donde se ejecuta (los artefactos nativos de Skiko varían por sistema operativo
            |y arquitectura; todos son Apache-2.0).
            |
        """.trimMargin()
        target.asFile.writeText(header + "\n" + body.trim() + "\n")
    }
}

// SBOM CycloneDX: `./gradlew :desktopApp:cyclonedxBom` -> build/reports/cyclonedx/.
// No se versiona; se genera para cada release.
