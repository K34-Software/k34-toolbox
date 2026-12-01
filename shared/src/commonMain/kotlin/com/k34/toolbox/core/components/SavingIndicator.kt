package com.k34.toolbox.core.components

import com.k34.toolbox.core.i18n.commonStrings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.designsystem.K34Spacing

/// Indicador transitorio de "Guardando…": aparece mientras haya una escritura en
/// vuelo (viewModel.isSaving) y desaparece sola. Única señal de feedback para las
/// escrituras a SQLite, que hoy son fire-and-forget sin ningún indicio en pantalla.
@Composable
fun SavingIndicator(
    isSaving: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isSaving,
        modifier = modifier,
        enter = fadeIn(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)) +
            scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)),
        exit = fadeOut() + scaleOut(targetScale = 0.9f),
    ) {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(20.dp))
                .padding(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(commonStrings().saving, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
