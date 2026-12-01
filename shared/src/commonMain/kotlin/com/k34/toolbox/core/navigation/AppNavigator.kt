package com.k34.toolbox.core.navigation

import com.k34.toolbox.core.i18n.commonStrings
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.painterResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.ui.screen.MonthViewScreen
import com.k34.toolbox.core.designsystem.K34Motion
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.settings.AppSettings
import com.k34.toolbox.notes.ui.screen.NotesScreen
import com.k34.toolbox.budgets.ui.screen.BudgetsScreen
import com.k34.toolbox.core.ui.screen.SettingsCoreScreen
import com.k34.toolbox.expenses.ui.screen.ExpensesScreen

@Composable
fun AppNavigator(settings: AppSettings) {
    val activeModules = ModuleRegistry.getActiveModules(settings)

    // activeModules nunca está vacía: ModuleRegistry siempre añade Ajustes.
    when {
        activeModules.size == 1 -> {
            when (activeModules.first()) {
                K34Module.CALENDAR -> MonthViewScreen()
                K34Module.NOTES -> NotesScreen()
                K34Module.BUDGETS -> BudgetsScreen()
                K34Module.EXPENSES -> ExpensesScreen()
                K34Module.SETTINGS -> SettingsCoreScreen()
            }
        }

        else -> {
            var selectedModule by remember { mutableStateOf(activeModules.first()) }

            Column(modifier = Modifier.fillMaxSize()) {
                // Floating navigation menu (reserved space, not overlay)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = K34Spacing.lg),
                    contentAlignment = Alignment.TopCenter
                ) {
                    FloatingNavMenu(
                        activeModules = activeModules,
                        selectedModule = selectedModule,
                        onModuleSelected = { module ->
                            selectedModule = module
                        }
                    )
                }

                // Content area (no longer overlapped by menu)
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                ) {
                    when (selectedModule) {
                        K34Module.CALENDAR -> MonthViewScreen()
                        K34Module.NOTES -> NotesScreen()
                        K34Module.BUDGETS -> BudgetsScreen()
                        K34Module.EXPENSES -> ExpensesScreen()
                        K34Module.SETTINGS -> SettingsCoreScreen()
                    }
                }
            }
        }
    }
}

// Barra de navegación flotante estilo "pill": cada módulo es un icono que hace
// zoom al pasar el ratón y el activo se expande en una cápsula con color primario
// + etiqueta. Sin momentum (no es un gesto): springs críticamente amortiguados
// para el color, con un pelín de rebote solo en el zoom para que se sienta táctil.
@Composable
private fun FloatingNavMenu(
    activeModules: List<K34Module>,
    selectedModule: K34Module,
    onModuleSelected: (K34Module) -> Unit
) {
    Surface(
        modifier = Modifier.shadow(
            elevation = 16.dp,
            shape = RoundedCornerShape(28.dp),
            clip = false
        ),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            activeModules.forEach { module ->
                FloatingMenuIcon(
                    module = module,
                    isSelected = module == selectedModule,
                    onClick = { onModuleSelected(module) }
                )
            }
        }
    }
}

@Composable
private fun FloatingMenuIcon(
    module: K34Module,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    // Zoom del icono: base 1x, hover 1.12x, activo 1.24x. Rebote mínimo (tap táctil).
    val iconScale by animateFloatAsState(
        targetValue = when {
            isSelected -> 1.24f
            isHovered -> 1.12f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navIconScale"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primary
            isHovered -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            else -> Color.Transparent
        },
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = K34Motion.durNormal,
            easing = K34Motion.easeStandard
        ),
        label = "navContainerColor"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.onPrimary
            isHovered -> MaterialTheme.colorScheme.onSurface
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = K34Motion.durNormal,
            easing = K34Motion.easeStandard
        ),
        label = "navContentColor"
    )
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 6.dp else 0.dp,
        animationSpec = androidx.compose.animation.core.tween(K34Motion.durNormal),
        label = "navElevation"
    )

    val tooltipState = rememberTooltipState(isPersistent = false)

    Row(
        modifier = Modifier
            .height(48.dp)
            .shadow(elevation, RoundedCornerShape(18.dp), clip = false)
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = if (isSelected) 14.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = {
                Surface(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = commonStrings().moduleName(module),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            },
            state = tooltipState,
        ) {
            Icon(
                painter = painterResource(module.svgResource),
                contentDescription = commonStrings().moduleName(module),
                tint = contentColor,
                modifier = Modifier
                    .size(24.dp)
                    .scale(iconScale)
            )
        }

        // El módulo activo muestra su nombre dentro de la cápsula (M3 style)
        AnimatedVisibility(
            visible = isSelected,
            enter = expandHorizontally(
                androidx.compose.animation.core.tween(K34Motion.durNormal, easing = K34Motion.easeStandard)
            ) + fadeIn(androidx.compose.animation.core.tween(K34Motion.durFast)),
            exit = shrinkHorizontally(
                androidx.compose.animation.core.tween(K34Motion.durNormal, easing = K34Motion.easeStandard)
            ) + fadeOut(androidx.compose.animation.core.tween(K34Motion.durFast)),
        ) {
            Text(
                text = commonStrings().moduleName(module),
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ModulePlaceholder(moduleName: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$moduleName module coming soon")
    }
}
