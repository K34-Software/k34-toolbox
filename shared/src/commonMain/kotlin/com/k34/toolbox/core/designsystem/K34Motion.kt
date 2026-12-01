package com.k34.toolbox.core.designsystem

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

object K34Motion {
    val durInstant = 100
    val durFast = 180
    val durNormal = 280
    val durModerate = 420
    val durSlow = 1800

    val easeStandard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val easeEntrance: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val easeExit: Easing = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    val easeAmbient: Easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

    val staggerMicro = 30
    val staggerStandard = 70
    val staggerDramatic = 120
}
