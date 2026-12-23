package me.rerere.rikkahub.ui.pages.setting

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.File
import kotlin.math.roundToInt
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.ChatFontFamily
import me.rerere.rikkahub.data.datastore.DisplaySetting
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.richtext.MarkdownBlock
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.rikkahub.utils.plus
import org.koin.androidx.compose.koinViewModel

private val RETRYABLE_ERROR_OPTIONS = listOf(
    "408" to "408 请求超时",
    "409" to "409 冲突",
    "429" to "429 限流/频繁",
    "500" to "500 内部错误",
    "502" to "502 网关错误",
    "503" to "503 服务不可用",
    "504" to "504 网关超时",
    "520" to "520 未知错误",
    "522" to "522 连接超时",
    "524" to "524 响应超时",
    "timeout" to "Timeout 超时",
    "connection" to "Connection 断连",
    "eof" to "EOF 意外断流",
    "reset" to "Reset 连接重置",
    "overloaded" to "Overloaded 过载",
    "rate_limit" to "Rate Limit 限速",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingDisplayMessagePage(vm: SettingVM = koinViewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    var ds by remember(settings) { mutableStateOf(settings.displaySetting) }
    val context = LocalContext.current

    fun update(s: DisplaySetting) {
        ds = s
        vm.updateSettings(settings.copy(displaySetting = s))
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val fontDir = remember { File(context.filesDir, "custom_fonts").apply { mkdirs() } }
    val fontPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val destFile = File(fontDir, "custom_font_${System.currentTimeMillis()}.ttf")
            context.contentResolver.openInputStream(it)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            update(ds.copy(chatFontFamily = ChatFontFamily.CUSTOM, customFontPath = destFile.absolutePath))
        }
    }

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("消息显示") },
                navigationIcon = { BackButton() },
                scrollBehavior = scrollBehavior,
                colors = CustomColors.topBarColors
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = CustomColors.topBarColors.containerColor
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding + PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CardGroup(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    title = { Text(stringResource(R.string.setting_page_message_display_settings)) },
                ) {
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_show_user_avatar_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_show_user_avatar_desc)) },
                        trailingContent = { Switch(checked = ds.showUserAvatar, onCheckedChange = { update(ds.copy(showUserAvatar = it)) }) }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_show_assistant_bubble_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_show_assistant_bubble_desc)) },
                        trailingContent = { Switch(checked = ds.showAssistantBubble, onCheckedChange = { update(ds.copy(showAssistantBubble = it)) }) }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_chat_list_model_icon_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_chat_list_model_icon_desc)) },
                        trailingContent = { Switch(checked = ds.showModelIcon, onCheckedChange = { update(ds.copy(showModelIcon = it)) }) }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_show_model_name_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_show_model_name_desc)) },
                        trailingContent = { Switch(checked = ds.showModelName, onCheckedChange = { update(ds.copy(showModelName = it)) }) }
                    )
                    val shapeOptions = listOf(0 to "圆形", 1 to "方圆形", 2 to "方形")
                    item(
                        headlineContent = { Text("头像形状") },
                        supportingContent = {
                            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                                shapeOptions.forEachIndexed { idx, (mode, label) ->
                                    SegmentedButton(
                                        selected = ds.avatarShapeMode == mode,
                                        onClick = { update(ds.copy(avatarShapeMode = mode)) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, shapeOptions.size)
                                    ) { Text(label) }
                                }
                            }
                        }
                    )
                    item(
                        headlineContent = { Text("头像大小") },
                        supportingContent = {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Slider(value = ds.avatarSizeDp, onValueChange = { update(ds.copy(avatarSizeDp = it)) }, valueRange = 24f..60f, modifier = Modifier.weight(1f))
                                Text("${ds.avatarSizeDp.roundToInt()}dp")
                            }
                        }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_show_date_below_name_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_show_date_below_name_desc)) },
                        trailingContent = { Switch(checked = ds.showDateBelowName, onCheckedChange = { update(ds.copy(showDateBelowName = it)) }) }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_show_token_usage_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_show_token_usage_desc)) },
                        trailingContent = { Switch(checked = ds.showTokenUsage, onCheckedChange = { update(ds.copy(showTokenUsage = it)) }) }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_show_thinking_content_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_show_thinking_content_desc)) },
                        trailingContent = { Switch(checked = ds.showThinkingContent, onCheckedChange = { update(ds.copy(showThinkingContent = it)) }) }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_auto_collapse_thinking_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_auto_collapse_thinking_desc)) },
                        trailingContent = { Switch(checked = ds.autoCloseThinking, onCheckedChange = { update(ds.copy(autoCloseThinking = it)) }) }
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_enable_latex_rendering_title)) },
                        supportingContent = { Text(stringResource(R.string.setting_display_page_enable_latex_rendering_desc)) },
                        trailingContent = { Switch(checked = ds.enableLatexRendering, onCheckedChange = { update(ds.copy(enableLatexRendering = it)) }) }
                    )
                    val fontOptions = listOf(
                        ChatFontFamily.DEFAULT to stringResource(R.string.setting_display_page_chat_font_family_default),
                        ChatFontFamily.SERIF to stringResource(R.string.setting_display_page_chat_font_family_serif),
                        ChatFontFamily.MONOSPACE to stringResource(R.string.setting_display_page_chat_font_family_monospace),
                    )
                    item(
                        headlineContent = { Text(stringResource(R.string.setting_display_page_chat_font_family_title)) },
                        supportingContent = {
                            SingleChoiceSegmentedButtonRow(Modifier.padding(top = 4.dp).fillMaxWidth()) {
                                fontOptions.forEachIndexed { idx, (f, label) ->
                                    SegmentedButton(
                                        selected = ds.chatFontFamily == f,
                                        onClick = { update(ds.copy(chatFontFamily = f)) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, fontOptions.size)
                                    ) { Text(label) }
                                }
                            }
                        }
                    )
                    item(
                        headlineContent = { Text("消息字体大小（支持1%微调）") },
                        supportingContent = {
                            Column {
                                val pct = (ds.fontSizeRatio * 100).roundToInt()
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { update(ds.copy(fontSizeRatio = ((pct - 1).coerceIn(50, 200)) / 100f)) }) { Text("-1%") }
                                    Slider(
                                        value = ds.fontSizeRatio,
                                        onValueChange = { update(ds.copy(fontSizeRatio = (it * 100).roundToInt() / 100f)) },
                                        valueRange = 0.5f..2f,
                                        steps = 0,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { update(ds.copy(fontSizeRatio = ((pct + 1).coerceIn(50, 200)) / 100f)) }) { Text("+1%") }
                                    Text("$pct%")
                                }
                                MarkdownBlock(
                                    content = stringResource(R.string.setting_display_page_font_size_preview),
                                    style = LocalTextStyle.current.copy(
                                        fontSize = LocalTextStyle.current.fontSize * ds.fontSizeRatio,
                                        lineHeight = LocalTextStyle.current.lineHeight * ds.fontSizeRatio
                                    )
                                )
                            }
                        }
                    )
                    item(
                        headlineContent = { Text("思维链字体大小（支持1%微调）") },
                        supportingContent = {
                            val pct = (ds.thinkingFontSizeRatio * 100).roundToInt()
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { update(ds.copy(thinkingFontSizeRatio = ((pct - 1).coerceIn(50, 200)) / 100f)) }) { Text("-1%") }
                                Slider(
                                    value = ds.thinkingFontSizeRatio,
                                    onValueChange = { update(ds.copy(thinkingFontSizeRatio = (it * 100).roundToInt() / 100f)) },
                                    valueRange = 0.5f..2.0f,
                                    steps = 0,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { update(ds.copy(thinkingFontSizeRatio = ((pct + 1).coerceIn(50, 200)) / 100f)) }) { Text("+1%") }
                                Text("$pct%")
                            }
                        }
                    )
                }
            }

            item {
                CardGroup(modifier = Modifier.padding(horizontal = 8.dp), title = { Text("自定义字体") }) {
                    item(
                        headlineContent = { Text("导入自定义字体") },
                        supportingContent = {
                            Text(if (ds.customFontPath.isNotBlank() && File(ds.customFontPath).exists()) "当前: ${File(ds.customFontPath).name}" else "支持 .ttf / .otf")
                        },
                        trailingContent = {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (ds.customFontPath.isNotBlank()) {
                                    TextButton(onClick = {
                                        File(ds.customFontPath).delete()
                                        update(ds.copy(customFontPath = "", chatFontFamily = ChatFontFamily.DEFAULT))
                                    }) { Text("清除") }
                                }
                                TextButton(onClick = { fontPickerLauncher.launch(arrayOf("*/*")) }) { Text("选择字体") }
                            }
                        }
                    )
                }
            }

            item {
                CardGroup(modifier = Modifier.padding(horizontal = 8.dp), title = { Text("重新生成与多版本") }) {
                    item(
                        headlineContent = { Text("重新生成保留旧版本") },
                        supportingContent = { Text("开启后重新生成会保留之前的回答，消息下方用左右箭头来回切换；关闭则恢复原版覆盖") },
                        trailingContent = {
                            Switch(
                                checked = ds.keepMultipleRegenerateVersions,
                                onCheckedChange = { update(ds.copy(keepMultipleRegenerateVersions = it)) }
                            )
                        }
                    )
                }
            }

            item {
                CardGroup(modifier = Modifier.padding(horizontal = 8.dp), title = { Text("报错自动重试") }) {
                    item(
                        headlineContent = { Text("启用自动重试") },
                        supportingContent = { Text("遇到下方勾选的临时报错时自动等待重试；余额不足、401/403等鉴权错误不会重试") },
                        trailingContent = {
                            Switch(
                                checked = ds.autoRetryEnabled,
                                onCheckedChange = { update(ds.copy(autoRetryEnabled = it)) }
                            )
                        }
                    )
                    if (ds.autoRetryEnabled) {
                        val attemptOptions = listOf(1, 2, 3, 5, 10)
                        item(
                            headlineContent = { Text("最大重试次数") },
                            supportingContent = {
                                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                                    attemptOptions.forEachIndexed { idx, count ->
                                        SegmentedButton(
                                            selected = ds.autoRetryMaxAttempts == count,
                                            onClick = { update(ds.copy(autoRetryMaxAttempts = count)) },
                                            shape = SegmentedButtonDefaults.itemShape(idx, attemptOptions.size)
                                        ) { Text("${count}次") }
                                    }
                                }
                            }
                        )
                        val delayOptions = listOf(2, 5, 10, 30)
                        item(
                            headlineContent = { Text("重试间隔（可微调）") },
                            supportingContent = {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                                        delayOptions.forEachIndexed { idx, sec ->
                                            SegmentedButton(
                                                selected = ds.autoRetryDelaySeconds == sec,
                                                onClick = { update(ds.copy(autoRetryDelaySeconds = sec)) },
                                                shape = SegmentedButtonDefaults.itemShape(idx, delayOptions.size)
                                            ) { Text("${sec}秒") }
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Slider(
                                            value = ds.autoRetryDelaySeconds.toFloat(),
                                            onValueChange = { update(ds.copy(autoRetryDelaySeconds = it.roundToInt().coerceIn(1, 60))) },
                                            valueRange = 1f..60f,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text("${ds.autoRetryDelaySeconds}秒")
                                    }
                                }
                            }
                        )
                        item(
                            headlineContent = { Text("触发重试的报错类型") },
                            supportingContent = {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    RETRYABLE_ERROR_OPTIONS.forEach { (code, label) ->
                                        val selected = ds.autoRetryErrorCodes.any { it.equals(code, ignoreCase = true) }
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                val next = if (selected) {
                                                    ds.autoRetryErrorCodes.filterNot { it.equals(code, ignoreCase = true) }
                                                } else {
                                                    ds.autoRetryErrorCodes + code
                                                }
                                                update(ds.copy(autoRetryErrorCodes = next))
                                            },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
