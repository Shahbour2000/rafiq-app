package com.rafiq.app.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** 4dp grid, 16dp screen gutters, one corner radius for interactive surfaces (plan section 16). */
object RafiqSpacing {
    val unit = 4.dp
    val small = unit * 2
    val medium = unit * 4
    val large = unit * 6
    val gutter = 16.dp
    val minTouchTarget = 48.dp
}

object RafiqShapes {
    val interactive = RoundedCornerShape(12.dp)
}
