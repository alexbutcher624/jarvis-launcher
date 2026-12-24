package com.jarvis.launcher.ui.home

import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.data.AppInfo
import com.jarvis.launcher.ui.theme.LocalLauncherTheme
import kotlinx.coroutines.launch

fun Drawable.toBitmapCompat(): android.graphics.Bitmap {
    if (this is android.graphics.drawable.BitmapDrawable) return this.bitmap
    val w = if (intrinsicWidth > 0) intrinsicWidth else 192
    val h = if (intrinsicHeight > 0) intrinsicHeight else 192
    val bitmap = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    setBounds(0, 0, w, h)
    draw(canvas)
    return bitmap
}

@Composable
fun appIconShape(shape: String): androidx.compose.ui.graphics.Shape = when (shape) {
    "circle" -> CircleShape
    "rounded" -> RoundedCornerShape(28.dp)
    else -> RoundedCornerShape(24.dp) // squircle approximation
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGrid(
    apps: List<AppInfo>,
    columns: Int,
    rows: Int,
    iconShape: String,
    iconScale: Float,
    showLabels: Boolean,
    modifier: Modifier = Modifier,
    onLongPressApp: ((AppInfo) -> Unit)? = null,
    onLaunch: (AppInfo) -> Unit,
    badges: Map<String, Int> = emptyMap(),
    tintIcons: Boolean = false
) {
    val theme = LocalLauncherTheme.current
    val perPage = columns * rows
    val pages = apps.chunked(perPage).ifEmpty { listOf(emptyList()) }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(pages[page], key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .combinedClickable(
                                onClick = { onLaunch(app) },
                                onLongClick = { onLongPressApp?.invoke(app) }
                            )
                    ) {
                        val iconSize = (52 * iconScale).dp
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(iconSize)
                                    .clip(appIconShape(iconShape))
                                    .background(theme.surfaceTranslucent),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = remember(app.packageName) { app.icon.toBitmapCompat().asImageBitmap() },
                                    contentDescription = app.label,
                                    colorFilter = if (tintIcons) androidx.compose.ui.graphics.ColorFilter.tint(theme.primary, androidx.compose.ui.graphics.BlendMode.SrcIn) else null,
                                    modifier = Modifier.size(iconSize * 0.82f)
                                )
                            }
                            val count = badges[app.packageName] ?: 0
                            if (count > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF453A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (count > 9) "9+" else count.toString(),
                                        color = Color.White, fontSize = 10.sp
                                    )
                                }
                            }
                        }
                        if (showLabels) {
                            Text(
                                text = app.label,
                                color = theme.textPrimary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
        // Page indicator
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pages.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (active) 7.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) theme.textPrimary else theme.textSecondary.copy(alpha = 0.5f))
                )
            }
        }
    }
}
