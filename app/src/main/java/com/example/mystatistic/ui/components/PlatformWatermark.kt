package com.example.mystatistic.ui.components
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mystatistic.R
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import com.example.mystatistic.data.manuals.PlatformCatalog

@Composable
fun PlatformWatermark(
    platform: String?,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    alpha: Float = 0.18f,
    monochrome: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val resId = remember(platform) { PlatformCatalog.iconFor(platform) } ?: return
    val tint = if (monochrome) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f) else Color.Unspecified


//    Image(
//        painter = painterResource(id = resId),
//        contentDescription = null,
//        colorFilter = ColorFilter.tint(tint),
//        modifier = modifier
//            .size(size)
//            .alpha(alpha)
//            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
//    )

    Icon(
        painter = painterResource(id = resId),
        contentDescription = null,
        tint = if (monochrome) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        else Color.Unspecified,
        modifier = modifier.size(size).alpha(alpha).then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
    )
}


@DrawableRes
private fun platformToDrawable(platform: String?): Int? {
    if (platform.isNullOrBlank()) return null
    val p = platform.lowercase().trim()
    Log.d(p, "  platfrom  ")
    return when {

// PlayStation
        p in listOf("playstation 5", "playstation4") -> R.drawable.ic_platform_ps
// Xbox
        p.contains("xbox") || p in listOf("xsx", "xss") -> R.drawable.ic_platform_xbox
// Nintendo Switch
        p.contains("nintendo switch") -> R.drawable.ic_platform_switch_2
// PC / Windows / Steam
        p in listOf("pc", "windows", "steam") -> R.drawable.ic_platform_pc
        // PC / Windows / Steam
        p.contains("deck") -> R.drawable.ic_platform_deck
// Nintendo (общая)
        p.contains("Nintendo 3DS") -> R.drawable.ic_platform_ds
        else -> null
    }
}

