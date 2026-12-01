package com.k34.toolbox.core.onboarding

import com.k34.toolbox.core.util.appDataFolderPath
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.components.CutCornerButton
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.designsystem.K34ThemeMode
import com.k34.toolbox.core.onboarding.i18n.OnboardingStrings
import com.k34.toolbox.core.onboarding.i18n.onboardingStrings
import com.k34.toolbox.core.settings.AppSettingsRepository
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_budgets
import toolbox.shared.generated.resources.ic_calendar
import toolbox.shared.generated.resources.ic_check
import toolbox.shared.generated.resources.ic_expenses
import toolbox.shared.generated.resources.ic_folder
import toolbox.shared.generated.resources.ic_notes
import java.io.File

private const val TOTAL_STEPS = 3

@Composable
fun OnboardingScreen() {
    val settingsRepository = koinInject<AppSettingsRepository>()
    val scope = rememberCoroutineScope()
    val strings = onboardingStrings()

    var step by remember { mutableStateOf(0) }
    var selectedTheme by remember { mutableStateOf(K34ThemeMode.SYSTEM) }
    var calendarEnabled by remember { mutableStateOf(true) }
    var notesEnabled by remember { mutableStateOf(true) }
    var budgetsEnabled by remember { mutableStateOf(true) }
    var expensesEnabled by remember { mutableStateOf(true) }
    var selectedFolder by remember { mutableStateOf<String?>(null) }

    // El mockup de arriba reacciona a cada elección: un giro (rotationTarget) en
    // cambios de paso/tema, y un pulso de escala + wobble (pulseTrigger) en cualquier
    // elección, incluidos los toggles de módulos.
    var rotationTarget by remember { mutableFloatStateOf(0f) }
    var pulseTrigger by remember { mutableIntStateOf(0) }

    val mockupRotationY by animateFloatAsState(
        targetValue = rotationTarget,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 90f),
        label = "MockupSpin",
    )
    val pulseScale = remember { Animatable(1f) }
    val pulseWobble = remember { Animatable(0f) }
    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger == 0) return@LaunchedEffect
        launch {
            pulseScale.animateTo(1.06f, spring(dampingRatio = 0.5f, stiffness = 300f))
            pulseScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 250f))
        }
        launch {
            pulseWobble.animateTo(5f, spring(dampingRatio = 0.35f, stiffness = 400f))
            pulseWobble.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 300f))
        }
    }

    fun goNext() {
        step++
        rotationTarget += 360f
        pulseTrigger++
    }

    fun goBack() {
        step--
        rotationTarget -= 360f
        pulseTrigger++
    }

    // Con scroll: si la ventana es más baja que el contenido (el paso 2 mide unos
    // 720 dp), sin él la Column recortaba la fila de botones y "Siguiente" se
    // veía como un botón cian vacío. heightIn(min = alto visible) mantiene el
    // contenido centrado cuando sí cabe.
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val visibleHeight = maxHeight
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = visibleHeight)
            .padding(K34Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StepDots(step = step, totalSteps = TOTAL_STEPS)

            Spacer(Modifier.height(K34Spacing.lg))

            OnboardingMockup(
                strings = strings,
                step = step,
                rotationY = mockupRotationY,
                scale = pulseScale.value,
                wobble = pulseWobble.value,
                selectedTheme = selectedTheme,
                calendarEnabled = calendarEnabled,
                notesEnabled = notesEnabled,
                budgetsEnabled = budgetsEnabled,
                expensesEnabled = expensesEnabled,
                selectedFolder = selectedFolder,
            )

            Spacer(Modifier.height(K34Spacing.xl))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val offsetSpec = spring<androidx.compose.ui.unit.IntOffset>(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    )
                    if (targetState > initialState) {
                        (slideInHorizontally(offsetSpec) { it / 3 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(offsetSpec) { -it / 3 } + fadeOut(tween(150)))
                    } else {
                        (slideInHorizontally(offsetSpec) { -it / 3 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(offsetSpec) { it / 3 } + fadeOut(tween(150)))
                    }
                },
                label = "OnboardingStepContent",
            ) { targetStep ->
                when (targetStep) {
                    0 -> ThemeStep(
                        strings = strings,
                        selectedTheme = selectedTheme,
                        onThemeSelected = {
                            selectedTheme = it
                            rotationTarget += 360f
                            pulseTrigger++
                        },
                    )

                    1 -> ModulesStep(
                        strings = strings,
                        calendarEnabled = calendarEnabled,
                        onCalendarChanged = { calendarEnabled = it; pulseTrigger++ },
                        notesEnabled = notesEnabled,
                        onNotesChanged = { notesEnabled = it; pulseTrigger++ },
                        budgetsEnabled = budgetsEnabled,
                        onBudgetsChanged = { budgetsEnabled = it; pulseTrigger++ },
                        expensesEnabled = expensesEnabled,
                        onExpensesChanged = { expensesEnabled = it; pulseTrigger++ },
                    )

                    else -> DataFolderStep(
                        strings = strings,
                        selectedFolder = selectedFolder,
                        onFolderSelected = { selectedFolder = it; pulseTrigger++ },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = K34Spacing.xl),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    OutlinedButton(onClick = { goBack() }) {
                        Text(strings.backButton)
                    }
                } else {
                    Spacer(Modifier)
                }

                if (step < TOTAL_STEPS - 1) {
                    CutCornerButton(
                        text = strings.nextButton,
                        modifier = Modifier.widthIn(min = 140.dp),
                        onClick = { goNext() },
                    )
                } else {
                    CutCornerButton(
                        text = strings.finishButton,
                        modifier = Modifier.widthIn(min = 140.dp),
                        onClick = {
                            scope.launch {
                                val folder = selectedFolder ?: appDataFolderPath()
                                settingsRepository.updateTheme(selectedTheme)
                                settingsRepository.updateModulesEnabled(
                                    calendarEnabled = calendarEnabled,
                                    notesEnabled = notesEnabled,
                                    budgetsEnabled = budgetsEnabled,
                                    expensesEnabled = expensesEnabled,
                                )
                                settingsRepository.updateDataFolderPath(folder)
                            }
                        },
                    )
                }
            }
        }
    }
    }
}

/// Indicador de progreso: el punto activo se estira y cambia de color con un spring
/// suave, sin overshoot (es un indicador de estado, no un gesto con momentum).
@Composable
private fun StepDots(step: Int, totalSteps: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        repeat(totalSteps) { index ->
            val active = index == step
            val dotWidth by animateDpAsState(
                targetValue = if (active) 24.dp else 8.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                label = "StepDotWidth",
            )
            val dotColor by animateColorAsState(
                targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                label = "StepDotColor",
            )
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(dotWidth)
                    .background(dotColor, RoundedCornerShape(4.dp)),
            )
        }
    }
}

/// La "tarjeta" hero del onboarding: gira (rotationY) y se agranda (scale) cada vez que
/// el usuario elige algo o cambia de pregunta, con un wobble (rotationZ) de remate.
/// El contenido interno hace crossfade entre las tres vistas previas.
@Composable
private fun OnboardingMockup(
    strings: OnboardingStrings,
    step: Int,
    rotationY: Float,
    scale: Float,
    wobble: Float,
    selectedTheme: K34ThemeMode,
    calendarEnabled: Boolean,
    notesEnabled: Boolean,
    budgetsEnabled: Boolean,
    expensesEnabled: Boolean,
    selectedFolder: String?,
) {
    CutCornerSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .graphicsLayer {
                this.rotationY = rotationY
                this.rotationZ = wobble
                this.scaleX = scale
                this.scaleY = scale
                cameraDistance = 16f * density
            },
        cornerSize = 20.dp,
        elevation = 20.dp,
        gradientColors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        contentAlignment = Alignment.Center,
        contentPadding = K34Spacing.lg,
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (fadeIn(tween(260)) + scaleIn(initialScale = 0.9f, animationSpec = tween(260))) togetherWith
                    fadeOut(tween(150))
            },
            label = "MockupContent",
        ) { targetStep ->
            when (targetStep) {
                0 -> ThemeMockupPreview(strings, selectedTheme)
                1 -> ModulesMockupPreview(strings, calendarEnabled, notesEnabled, budgetsEnabled, expensesEnabled)
                else -> FolderMockupPreview(strings, selectedFolder)
            }
        }
    }
}

@Composable
private fun ThemeMockupPreview(strings: OnboardingStrings, theme: K34ThemeMode) {
    val (bg, bar, line) = when (theme) {
        K34ThemeMode.LIGHT -> Triple(Color(0xFFF5F5F5), Color(0xFFE0E0E0), Color(0xFFB0B0B0))
        K34ThemeMode.DARK -> Triple(Color(0xFF1C1C1E), Color(0xFF2C2C2E), Color(0xFF6E6E73))
        K34ThemeMode.SYSTEM -> Triple(Color(0xFF9E9E9E), Color(0xFF7A7A7E), Color(0xFFC7C7CC))
    }
    val animatedBg by animateColorAsState(bg, label = "ThemePreviewBg")
    val animatedBar by animateColorAsState(bar, label = "ThemePreviewBar")
    val animatedLine by animateColorAsState(line, label = "ThemePreviewLine")

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(K34Spacing.md)) {
        Box(
            modifier = Modifier
                .size(width = 140.dp, height = 96.dp)
                .background(animatedBg, RoundedCornerShape(14.dp))
                .padding(K34Spacing.sm),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
                Box(Modifier.fillMaxWidth().height(10.dp).background(animatedBar, RoundedCornerShape(4.dp)))
                Spacer(Modifier.height(K34Spacing.xs))
                Box(Modifier.fillMaxWidth().height(6.dp).background(animatedLine, RoundedCornerShape(3.dp)))
                Box(Modifier.fillMaxWidth(0.7f).height(6.dp).background(animatedLine, RoundedCornerShape(3.dp)))
                Box(Modifier.fillMaxWidth(0.45f).height(6.dp).background(animatedLine, RoundedCornerShape(3.dp)))
            }
        }
        Text(
            when (theme) {
                K34ThemeMode.LIGHT -> strings.themeLight
                K34ThemeMode.DARK -> strings.themeDark
                K34ThemeMode.SYSTEM -> strings.themeSystem
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ModulesMockupPreview(
    strings: OnboardingStrings,
    calendarEnabled: Boolean,
    notesEnabled: Boolean,
    budgetsEnabled: Boolean,
    expensesEnabled: Boolean,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(K34Spacing.md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(K34Spacing.md)) {
            ModuleChip(Res.drawable.ic_calendar, strings.moduleCalendar, calendarEnabled)
            ModuleChip(Res.drawable.ic_notes, strings.moduleNotes, notesEnabled)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(K34Spacing.md)) {
            ModuleChip(Res.drawable.ic_budgets, strings.moduleBudgets, budgetsEnabled)
            ModuleChip(Res.drawable.ic_expenses, strings.moduleExpenses, expensesEnabled)
        }
    }
}

@Composable
private fun ModuleChip(icon: DrawableResource, label: String, enabled: Boolean) {
    val chipScale by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "ModuleChipScale",
    )
    val chipColor by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
        label = "ModuleChipColor",
    )
    val iconTint by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "ModuleChipIconTint",
    )
    Box(
        modifier = Modifier
            .size(52.dp)
            .scale(chipScale)
            .background(chipColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun FolderMockupPreview(strings: OnboardingStrings, selectedFolder: String?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_folder),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(36.dp),
            )
        }
        Text(
            selectedFolder?.let { File(it).name } ?: strings.folderDefault,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ThemeStep(
    strings: OnboardingStrings,
    selectedTheme: K34ThemeMode,
    onThemeSelected: (K34ThemeMode) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(K34Spacing.sm),
    ) {
        Text(strings.themeStepTitle, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(K34Spacing.xs))
        K34ThemeMode.entries.forEach { theme ->
            val isSelected = selectedTheme == theme
            SelectableOptionRow(
                isSelected = isSelected,
                onClick = { onThemeSelected(theme) },
            ) {
                Text(
                    when (theme) {
                        K34ThemeMode.LIGHT -> strings.themeLight
                        K34ThemeMode.DARK -> strings.themeDark
                        K34ThemeMode.SYSTEM -> strings.themeSystem
                    },
                    modifier = Modifier.weight(1f),
                )
                if (isSelected) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModulesStep(
    strings: OnboardingStrings,
    calendarEnabled: Boolean,
    onCalendarChanged: (Boolean) -> Unit,
    notesEnabled: Boolean,
    onNotesChanged: (Boolean) -> Unit,
    budgetsEnabled: Boolean,
    onBudgetsChanged: (Boolean) -> Unit,
    expensesEnabled: Boolean,
    onExpensesChanged: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(K34Spacing.md),
    ) {
        Text(strings.modulesStepTitle, style = MaterialTheme.typography.headlineSmall)

        ModuleToggle(Res.drawable.ic_calendar, strings.moduleCalendar, calendarEnabled, onCalendarChanged)
        ModuleToggle(Res.drawable.ic_notes, strings.moduleNotes, notesEnabled, onNotesChanged)
        ModuleToggle(Res.drawable.ic_budgets, strings.moduleBudgets, budgetsEnabled, onBudgetsChanged)
        ModuleToggle(Res.drawable.ic_expenses, strings.moduleExpenses, expensesEnabled, onExpensesChanged)
    }
}

@Composable
private fun ModuleToggle(icon: DrawableResource, label: String, enabled: Boolean, onChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .padding(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(label)
        }
        Switch(checked = enabled, onCheckedChange = onChanged)
    }
}

@Composable
private fun DataFolderStep(
    strings: OnboardingStrings,
    selectedFolder: String?,
    onFolderSelected: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(K34Spacing.md),
    ) {
        Text(strings.dataFolderStepTitle, style = MaterialTheme.typography.headlineSmall)

        Text(
            strings.dataFolderExplanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            strings.dataFolderSelectedLabel(selectedFolder ?: strings.dataFolderDefaultHint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        CutCornerButton(
            text = strings.useDefaultFolderButton,
            onClick = {
                onFolderSelected(appDataFolderPath())
            },
        )
    }
}
