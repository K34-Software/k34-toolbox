package com.k34.toolbox.core.util

/// Todas las URL externas propias de la app, en un solo sitio. Las de las
/// librerías de terceros siguen en su lista de "Acerca de" (SettingsScreen).
object AppLinks {
    const val GITHUB_ORG = "K34-Software"

    const val WEBSITE = "https://k34.es"

    const val REPOSITORY = "https://github.com/$GITHUB_ORG/k34-toolbox"

    /// Privacidad de la app (no la de la web, que trata datos que la app no
    /// recoge). Mientras no haya una página propia, el documento del repositorio.
    const val PRIVACY = "$REPOSITORY/blob/main/docs/PRIVACY.md"

    const val LICENSE = "$REPOSITORY/blob/main/LICENSE"

    // Aviso legal: no se añade hasta que exista la página.

    val all: List<String> = listOf(WEBSITE, REPOSITORY, PRIVACY, LICENSE)
}
