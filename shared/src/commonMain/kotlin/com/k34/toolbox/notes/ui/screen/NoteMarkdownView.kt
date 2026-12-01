package com.k34.toolbox.notes.ui.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import com.k34.toolbox.core.designsystem.K34DenseTextStyles
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography

/// Vista de lectura de una nota: renderiza su Markdown (GFM: títulos, listas,
/// tareas, tablas, citas, código) con los colores y la tipografía del tema K34,
/// claro u oscuro según MaterialTheme.
///
/// Los enlaces se muestran como texto normal y no se pueden abrir: la app solo
/// abre el navegador desde Ajustes -> Acerca de (lo dice docs/PRIVACY.md). Se
/// consigue con un UriHandler que no hace nada (cubre también las URL sueltas que
/// GFM convierte en enlace) y un estilo de enlace vacío. Las imágenes usan el
/// NoOpImageTransformer por defecto de la librería: no se descarga nada.
///
/// [scrollable] = false cuando la vista va dentro de un contenedor que ya hace
/// scroll vertical (el panel del evento): dos scroll verticales anidados no se
/// pueden medir.
@Composable
fun NoteMarkdownView(content: String, modifier: Modifier = Modifier, scrollable: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    // Cuerpo denso K34 (peso Medium, "párrafos de nota"): con el cuerpo normal
    // (Bold) la **negrita** de Markdown no se distinguía del resto del texto.
    val body = K34DenseTextStyles.body
    CompositionLocalProvider(LocalUriHandler provides NoOpUriHandler) {
        Markdown(
            content = content,
            colors = markdownColor(
                text = colors.onSurface,
                codeBackground = colors.surfaceContainerHighest,
                inlineCodeBackground = colors.surfaceContainerHighest,
                dividerColor = colors.outlineVariant,
                tableBackground = colors.surfaceContainerLow,
            ),
            // Solo estilos definidos en K34Typography (los que no lo están caen en los de
            // Material, con otro peso) y una escala acorde a un panel de nota, no la de
            // la librería (displayLarge para h1).
            typography = markdownTypography(
                h1 = type.headlineSmall,
                h2 = type.titleLarge,
                h3 = type.titleMedium,
                h4 = type.titleMedium,
                h5 = type.titleMedium,
                h6 = type.titleMedium,
                text = body,
                code = K34DenseTextStyles.bodySmall.copy(fontFamily = FontFamily.Monospace),
                inlineCode = body.copy(fontFamily = FontFamily.Monospace),
                quote = body.copy(fontStyle = FontStyle.Italic, color = colors.onSurfaceVariant),
                paragraph = body,
                ordered = body,
                bullet = body,
                list = body,
                textLink = TextLinkStyles(style = SpanStyle()),
                table = K34DenseTextStyles.bodySmall,
            ),
            modifier = modifier.fillMaxWidth().let {
                if (scrollable) it.verticalScroll(rememberScrollState()) else it
            },
        )
    }
}

private object NoOpUriHandler : UriHandler {
    override fun openUri(uri: String) = Unit
}
