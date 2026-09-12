package com.redwind.hyperorig.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.utils.overScrollVertical

/** Miuix rebound first, then title collapse; callers disable the platform stretch effect. */
@Composable
fun Modifier.miuixPageScroll(scrollBehavior: ScrollBehavior?): Modifier {
    val rebound = overScrollVertical()
    return if (scrollBehavior == null) rebound else rebound.nestedScroll(scrollBehavior.nestedScrollConnection)
}