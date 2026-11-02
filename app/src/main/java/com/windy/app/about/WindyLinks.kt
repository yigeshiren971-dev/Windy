package com.windy.app.about

import com.windy.app.R
import com.windy.app.i18n.tr
import java.net.URLEncoder

/**
 * Links for this Windy derivative.
 * Update checks stay off ([UPDATES_ENABLED]) so the app never queries upstream Mika releases.
 */
object WindyLinks {
    const val UPDATES_ENABLED = false
    const val REPO = "https://github.com/yigeshiren971-dev/Windy"
    const val REPO_LABEL = "github.com/yigeshiren971-dev/Windy"
    const val README = "$REPO#readme"
    const val RELEASES = "$REPO/releases"
    const val NEW_ISSUE = "$REPO/issues/new"
    const val X = ""
    const val X_HANDLE = ""

    /** Left blank: this build does not link to the original author's X group. */
    const val X_GROUP = ""

    /** This repo's releases API. Unused while [UPDATES_ENABLED] is false. */
    const val LATEST_RELEASE_API = "https://api.github.com/repos/yigeshiren971-dev/Windy/releases/latest"

    /** 反馈时预先填进问题模板的设备与版本信息。 */
    data class Device(
        val manufacturer: String,
        val model: String,
        val androidRelease: String,
        val sdk: Int,
        val versionName: String,
        val build: String,
    )

    /** 预先填好的问题正文:机型、安卓版本、Windy 版本三行,下面留空几段给用户写。 */
    fun issueBody(d: Device): String {
        val model = if (d.model.startsWith(d.manufacturer, ignoreCase = true)) d.model else "${d.manufacturer} ${d.model}"
        return buildString {
            append(tr(R.string.issue_body, model.trim(), d.androidRelease, d.sdk, d.versionName, d.build))
        }
    }

    /** 新建问题的地址,标题留空、正文预先填好;参数按 URL 编码(空格写成 %20)。 */
    fun issueUrl(d: Device): String = "$NEW_ISSUE?title=&body=${encode(issueBody(d))}"

    private fun encode(s: String): String = URLEncoder.encode(s, "UTF-8").replace("+", "%20")
}
