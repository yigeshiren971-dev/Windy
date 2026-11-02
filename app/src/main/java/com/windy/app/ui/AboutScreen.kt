package com.windy.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import com.windy.app.R
import com.windy.app.about.ReleaseInfo
import com.windy.app.ui.components.MikaButton
import com.windy.app.ui.components.PageScaffold
import com.windy.app.ui.components.RowValue
import com.windy.app.ui.components.ValueTone
import com.windy.app.ui.theme.MikaIcons
import com.windy.app.ui.theme.MikaTheme
import com.windy.app.ui.theme.MikaType

/**
 * 关于 Windy:图标、名字、一句话介绍、版本号,以及隐私说明。
 * 检查更新、更新记录、联系作者、反馈、仓库、使用说明都不在这一页。
 * 有新版本时由 [AppUpdatePrompt] 在打开 App 时弹出,不从这里进。
 */
@Composable
fun AboutScreen(versionName: String, onBack: () -> Unit) {
    val c = MikaTheme.colors
    PageScaffold(AboutCopy.TITLE, onBack) {
        Hero(versionName)
        Row(
            Modifier.fillMaxWidth().padding(top = 2.dp).background(c.okSoft, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(MikaIcons.Shield, null, Modifier.padding(top = 1.dp).size(18.dp), tint = c.ok)
            Text(AboutCopy.DATA_NOTE, style = MikaType.Caption, color = c.ink2)
        }
    }
}

/**
 * 打开 App 时,若已查到更新的版本,弹出更新说明。点主要按钮会下载并用系统安装器升级。
 * 关掉之后,下次再打开(回到前台)还会再问;这一次前台里不反复弹。
 */
@Composable
fun AppUpdatePrompt(release: ReleaseInfo?, currentVersion: String, onOpenUrl: (String) -> Unit) {
    var starts by remember { mutableIntStateOf(0) }
    LifecycleStartEffect(Unit) {
        starts++
        onStopOrDispose { }
    }
    var dismissedStart by remember { mutableIntStateOf(-1) }
    var dismissedKey by remember { mutableStateOf<String?>(null) }
    val key = release?.let { "${it.versionCode ?: "-"}:${it.version}" }
    if (release != null && key != null && (dismissedKey != key || dismissedStart != starts)) {
        UpdateSheet(
            release, currentVersion, beta = false, onOpenUrl = onOpenUrl,
            onDismiss = {
                dismissedKey = key
                dismissedStart = starts
            },
        )
    }
}

@Composable
private fun Hero(versionName: String) {
    val c = MikaTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(R.drawable.windy_launcher_art), contentDescription = null,
            Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)),
        )
        Text("Windy", Modifier.padding(top = 12.dp), style = MikaType.Title, fontWeight = FontWeight.Bold, color = c.ink)
        Text(AboutCopy.TAGLINE, Modifier.padding(top = 4.dp), style = MikaType.Caption, color = c.ink2, textAlign = TextAlign.Center)
        Text(
            AboutCopy.version(versionName),
            Modifier.padding(top = 10.dp).testTag("about-version"),
            style = MikaType.Hint, color = c.ink3,
        )
    }
}

/** 行尾的值:转圈、红点加文字,或一段普通的值。 */
@Composable
internal fun TrailingValue(v: AboutCopy.CheckValue) {
    if (v.spinner) {
        CircularProgressIndicator(Modifier.size(16.dp).testTag("update-spinner"), color = MikaTheme.colors.accent, strokeWidth = 2.dp)
        return
    }
    if (v.dot) UpdateDot()
    v.text?.let { RowValue(it, if (v.highlight) ValueTone.Link else ValueTone.Plain) }
}

/** 有新版本时的小红点。 */
@Composable
internal fun UpdateDot(modifier: Modifier = Modifier) {
    Box(modifier.size(8.dp).background(MikaTheme.colors.bad, CircleShape).testTag("update-dot"))
}

@Composable
private fun ExternalMark() {
    Icon(MikaIcons.External, null, Modifier.size(15.dp), tint = MikaTheme.colors.ink3)
}

// ---------- 底部面板 ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutSheetFrame(title: String, sub: String?, tag: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = MikaTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        // 面板内容太高(矮屏、大字号)时整体能滚,底下的按钮总够得着
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp).testTag(tag),
        ) {
            Text(title, style = MikaType.Title, color = c.ink)
            sub?.let { Text(it, Modifier.padding(top = 2.dp), style = MikaType.Caption, color = c.ink3) }
            content()
        }
    }
}

/** 更新说明(Markdown),浅底、太长时在框里滚。 */
@Composable
private fun NotesBox(notes: String) {
    val c = MikaTheme.colors
    Box(
        Modifier.padding(top = 12.dp).fillMaxWidth().heightIn(max = 280.dp)
            .background(c.fill, RoundedCornerShape(12.dp)).verticalScroll(rememberScrollState()).padding(12.dp),
    ) {
        MarkdownText(notes, MikaType.Caption.copy(color = c.ink2))
    }
}

@Composable
private fun UpdateSheet(r: ReleaseInfo, current: String, beta: Boolean, onOpenUrl: (String) -> Unit, onDismiss: () -> Unit) {
    AboutSheetFrame(AboutCopy.updateTitle(r.version), AboutCopy.updateSub(current, beta, r.date), "update-sheet", onDismiss) {
        if (r.notes.isNotBlank()) NotesBox(r.notes)
        if (r.apkUrl != null) UpdateDownloadControls(r)
        else MikaButton(AboutCopy.UPDATE_DOWNLOAD, { onOpenUrl(r.pageUrl) }, Modifier.fillMaxWidth().padding(top = 14.dp))
        Text(
            AboutCopy.UPDATE_LATER,
            Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onDismiss).padding(vertical = 10.dp),
            style = MikaType.Caption, color = MikaTheme.colors.ink3, textAlign = TextAlign.Center,
        )
    }
}

/** Contact sheet. This build does not ship the original author's WeChat QR or X group link. */
@Composable
internal fun GroupSheet(onDismiss: () -> Unit) {
    val c = MikaTheme.colors
    AboutSheetFrame(AboutCopy.GROUP_SHEET_TITLE, null, "group-sheet", onDismiss) {
        Text(
            AboutCopy.GROUP_SHEET_SUB,
            Modifier.fillMaxWidth().padding(top = 12.dp),
            style = MikaType.Caption,
            color = c.ink2,
        )
    }
}
