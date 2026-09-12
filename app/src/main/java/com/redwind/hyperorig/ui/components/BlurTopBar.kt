package com.redwind.hyperorig.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur

/**
 * 捕获标题栏背后滚动内容的 Backdrop。
 * 底色使用页面自身的 backgroundColor 打底，避免 alpha 混合伪影。
 */
@Composable
fun rememberTopBarBackdrop(baseColor: Color): LayerBackdrop =
    rememberLayerBackdrop {
        drawRect(baseColor)
        drawContent()
    }

/**
 * 给标题栏加“微微透明 + 模糊”的毛玻璃效果。
 * 混合色使用页面自身背景色，半透明叠加在模糊内容之上。
 */
fun Modifier.topBarBlur(
    backdrop: LayerBackdrop,
    baseColor: Color,
    blurRadius: Float = 20f,
): Modifier = textureBlur(
    backdrop = backdrop,
    shape = RectangleShape,
    blurRadius = blurRadius,
    colors = BlurColors(
        blendColors = listOf(
            BlendColorEntry(color = baseColor.copy(alpha = 0.85f)),
        ),
    ),
)
