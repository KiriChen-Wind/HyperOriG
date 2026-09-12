package com.redwind.hyperorig.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.redwind.hyperorig.utils.ScopeRestarter
import com.redwind.hyperorig.ui.components.miuixPageScroll
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.redwind.hyperorig.R
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference

@Composable
fun SettingsPage(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    scrollBehavior: ScrollBehavior? = null,
    themeMode: MutableState<Int> = mutableStateOf(0),
    onThemeModeChange: (Int) -> Unit = {},
    openorig: MutableState<Boolean> = mutableStateOf(false),
    onOpenorigChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val restartState by ScopeRestarter.state.collectAsState()
    DisposableEffect(Unit) {
        ScopeRestarter.clearResult()
        onDispose { ScopeRestarter.clearResult() }
    }
    LaunchedEffect(restartState) {
        if (!restartState.running && restartState.outcome != null) {
            delay(10_000)
            ScopeRestarter.clearResult(restartState)
        }
    }
    val showRestartConfirmation = remember { mutableStateOf(false) }
    val showorigWarning = remember { mutableStateOf(false) }
    val themeOptions = listOf(
        stringResource(R.string.theme_follow_system),
        stringResource(R.string.theme_light),
        stringResource(R.string.theme_dark)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().miuixPageScroll(scrollBehavior),
        overscrollEffect = null,
        contentPadding = PaddingValues(top = contentPadding.calculateTopPadding(), bottom = contentPadding.calculateBottomPadding() + 32.dp)
    ) {
        item {
            Card(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                OverlayDropdownPreference(
                    title = stringResource(R.string.theme_title),
                    items = themeOptions,
                    selectedIndex = themeMode.value,
                    onSelectedIndexChange = { onThemeModeChange(it) }
                )
            }
        }

        item {
            Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                val summary = when {
                    restartState.running -> stringResource(R.string.restart_scope_running)
                    else -> when (restartState.outcome) {
                        ScopeRestarter.Outcome.SUCCESS -> stringResource(R.string.restart_scope_success, restartState.count)
                        ScopeRestarter.Outcome.PARTIAL -> stringResource(R.string.restart_scope_partial, restartState.count)
                        ScopeRestarter.Outcome.NO_PROCESSES -> stringResource(R.string.restart_scope_no_processes)
                        ScopeRestarter.Outcome.ROOT_FAILED -> stringResource(R.string.restart_scope_root_failed)
                        ScopeRestarter.Outcome.TIMEOUT -> stringResource(R.string.restart_scope_timeout)
                        ScopeRestarter.Outcome.FAILED -> stringResource(R.string.restart_scope_failed)
                        null -> stringResource(R.string.restart_scope_card_summary)
                    }
                }
                BasicComponent(
                    title = stringResource(R.string.restart_scope_title),
                    summary = summary,
                    onClick = {
                        if (!restartState.running) showRestartConfirmation.value = true
                    }
                )
            }
        }

        item {
            Card(modifier = Modifier.padding(horizontal = 12.dp, vertical = 0.dp)) {
                SwitchPreference(
                    title = stringResource(R.string.open_orig),
                    summary = stringResource(R.string.open_orig_summary),
                    checked = openorig.value,
                    onCheckedChange = {
                        if (it) {
                            showorigWarning.value = true
                        } else {
                            onOpenorigChange(false)
                        }
                    }
                )
            }
        }

        item {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp, bottom = 12.dp)
            )
        }

        item {
            Text(
                text = "我们",
                modifier = Modifier.padding(start = 28.dp, top = 2.dp, bottom = 0.dp),
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
        item {
            Card(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                BasicComponent(
                    title = "开发者",
                )
                BasicComponent(
                    title = "KiriChen | 陈有为",
                    summary = "追风团队成员",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://www.coolapk.com/u/22989975")
                            context.startActivity(this)
                        }
                    }
                )
                BasicComponent(
                    title = "加入内部测试、问题报告",
                )
                BasicComponent(
                    title = "AAA陈皮糖批发市场",
                    summary = "官方 Q Group",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://qun.qq.com/universal-share/share?ac=1&authKey=veiuXz4u6NenB8EoNjITTU5l%2Bzs8i1dbgL1w65GRBaP2Uj4z734aJKhPcgt0A2P6&busi_data=eyJncm91cENvZGUiOiI3NDEyNjcyOTgiLCJ0b2tlbiI6IlNNbkVGekFYaUVxRVZicnRUQ0ozRGRoS2dpNDdack9oUzhaVGVjTGNwZzBoN2ZuRjFPdzJSc3ZhYlA4UjZJNU4iLCJ1aW4iOiIxODQxOTM4MDQwIn0%3D&data=8ODFZUZTUtydXUELqSTZnuyFLThRvTZ3Ail6wXx3-VMJr8B14JSzrX2SMI5Q0_yF5MqzKrm2kq8LA7IZ4ci1Cw&svctype=4&tempid=h5_group_info")
                            context.startActivity(this)
                        }
                    }
                )
            }
        }
        item {
            Text(
                text = "开放",
                modifier = Modifier.padding(start = 28.dp, top = 0.dp, bottom = 0.dp),
                fontSize = 14.sp,
                color = Color.Gray
            )
        }

        item {
            Card(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                BasicComponent(
                    title = "项目开放",
                )
                BasicComponent(
                    title = "HyperOriG",
                    summary = "https://github.com/KiriChen-Wind/HyperOriG",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://github.com/KiriChen-Wind/HyperOriG")
                            context.startActivity(this)
                        }
                    }
                )
                BasicComponent(
                    title = "本项目引用的开放代码",
                )
                BasicComponent(
                    title = "HyperPods",
                    summary = "https://github.com/Art-Chen/HyperPods",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://github.com/Art-Chen/HyperPods")
                            context.startActivity(this)
                        }
                    }
                )
                BasicComponent(
                    title = "OppoPods",
                    summary = "https://github.com/Leaf-lsgtky/OppoPods",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://github.com/Leaf-lsgtky/OppoPods")
                            context.startActivity(this)
                        }
                    }
                )
                BasicComponent(
                    title = "OppoPods-Enhanced",
                    summary = "https://github.com/1812z/OppoPods",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://github.com/1812z/OppoPods")
                            context.startActivity(this)
                        }
                    }
                )
                BasicComponent(
                    title = "NiceHCK Controller",
                    summary = "https://github.com/ZaeXT/NiceHCK_Controller",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://github.com/ZaeXT/NiceHCK_Controller")
                            context.startActivity(this)
                        }
                    }
                )
                BasicComponent(
                    title = "Miuix",
                    summary = "https://github.com/compose-miuix-ui/miuix",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://github.com/compose-miuix-ui/miuix")
                            context.startActivity(this)
                        }
                    }
                )
                BasicComponent(
                    title = "LibXposed API",
                    summary = "https://github.com/libxposed/api",
                    onClick = {
                        Intent(Intent.ACTION_VIEW).apply {
                            this.data = Uri.parse("https://github.com/libxposed/api")
                            context.startActivity(this)
                        }
                    }
                )
            }
        }
    }

    OverlayDialog(
        title = stringResource(R.string.restart_scope_title),
        show = showRestartConfirmation.value,
        onDismissRequest = { showRestartConfirmation.value = false }
    ) {
        Text(
            text = stringResource(R.string.restart_scope_confirmation),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(
                text = stringResource(R.string.cancel),
                onClick = { showRestartConfirmation.value = false },
                modifier = Modifier.weight(1f)
            )
            TextButton(
                text = stringResource(R.string.restart_scope_continue),
                enabled = !restartState.running,
                onClick = {
                    showRestartConfirmation.value = false
                    ScopeRestarter.restart(context)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary()
            )
        }
    }
    OverlayDialog(
        title = stringResource(R.string.orig_warning_title),
        show = showorigWarning.value,
        onDismissRequest = {
            showorigWarning.value = false
        }
    ) {
        Text(
            text = stringResource(R.string.orig_warning),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Start
        )
        TextButton(
            text = stringResource(R.string.confirm),
            onClick = {
                showorigWarning.value = false
                onOpenorigChange(true)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColorsPrimary()
        )
    }
}
