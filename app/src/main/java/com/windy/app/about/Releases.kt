package com.windy.app.about

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/** 一个发布的版本:版本号(不带 v)、标题、更新说明(Markdown)、发布日期、发布页、APK 直链。 */
data class ReleaseInfo(
    val version: String,
    val name: String,
    /** 更新说明。 */
    val notes: String,
    /** 发布日期 yyyy-MM-dd;来源没写时为空。 */
    val date: String?,
    val pageUrl: String,
    val apkUrl: String?,
    /** APK 附件的字节数;接口没给时为空。 */
    val apkSize: Long? = null,
    /** APK 附件的摘要,形如 `sha256:<hex>`;较早的附件没有,这时只靠包名、版本号和签名把关。 */
    val apkDigest: String? = null,
    /** Android versionCode when the feed provides one. GitHub's release JSON does not. */
    val versionCode: Int? = null,
) {
    /**
     * Newer than the installed app. A feed versionCode wins when both sides have one;
     * otherwise the dotted version name is compared.
     */
    fun isNewerThan(versionName: String, versionCode: Int): Boolean {
        val code = this.versionCode
        if (code != null && versionCode > 0) {
            if (code > versionCode) return true
            if (code < versionCode) return false
        }
        return AppVersion.isNewer(version, versionName)
    }

    /** 「从 GitHub 下载」打开的地址:有 APK 直链就下 APK,没有就打开发布页。 */
    val downloadUrl: String get() = apkUrl ?: pageUrl
}

/**
 * 读 GitHub 发布页接口(releases/latest)的版本信息:tag_name、name、body、published_at、html_url,
 * 以及 assets 里适合本机的 APK 的 browser_download_url(见 [pickApk])。
 */
object Releases {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * 发布里除了全架构的 `Windy-v<版本>.apk`,还可能有只带某个架构原生库的包,名字以 `-<后缀>.apk` 结尾。
     * 键是 Android 的 ABI 名,值是附件名后缀。
     */
    private val ABI_APK_SUFFIX = mapOf("arm64-v8a" to "arm64")

    /** [deviceAbis] 是本机支持的 ABI,按偏好排序(Build.SUPPORTED_ABIS);为空时只取全架构包。 */
    fun fromGitHub(text: String, deviceAbis: List<String> = emptyList()): ReleaseInfo {
        val o = json.parseToJsonElement(text).jsonObject
        val tag = o.str("tag_name") ?: error("no tag_name")
        val body = o.str("body").orEmpty()
        val apk = o["assets"]?.let { a ->
            runCatching { a.jsonArray }.getOrNull()?.map { it.jsonObject }?.let { pickApk(it, deviceAbis) }
        }
        val version = AppVersion.normalize(tag)
        return ReleaseInfo(
            version = version,
            name = o.str("name")?.takeIf { it.isNotBlank() } ?: version,
            notes = body.trim(),
            date = o.str("published_at")?.take(10)?.takeIf { it.length == 10 },
            pageUrl = o.str("html_url") ?: "${WindyLinks.RELEASES}/tag/$tag",
            apkUrl = apk?.str("browser_download_url"),
            apkSize = apk?.strOrNumber("size")?.toLongOrNull(),
            apkDigest = apk?.str("digest"),
            versionCode = o.strOrNumber("versionCode")?.toIntOrNull(),
        )
    }

    /**
     * Public manifest (`updates/latest.json`). A copy of the GitHub releases JSON is accepted too.
     * Asset URLs may be `url` or `browser_download_url`. `sha256` may be hex or `sha256:<hex>`.
     */
    fun fromManifest(text: String, deviceAbis: List<String> = emptyList()): ReleaseInfo {
        val o = json.parseToJsonElement(text).jsonObject
        if (o.str("tag_name") != null) return fromGitHub(text, deviceAbis)
        val versionRaw = o.str("version") ?: o.str("versionName") ?: error("no version")
        val assets = o["assets"]?.let { runCatching { it.jsonArray.map { el -> el.jsonObject } }.getOrNull() }.orEmpty()
            .map { asset -> normalizeAsset(asset) }
        val apk = pickApk(assets, deviceAbis)
        val version = AppVersion.normalize(versionRaw)
        return ReleaseInfo(
            version = version,
            name = o.str("name")?.takeIf { it.isNotBlank() } ?: version,
            notes = (o.str("notes") ?: o.str("body")).orEmpty().trim(),
            date = (o.str("date") ?: o.str("publishedAt") ?: o.str("published_at"))?.take(10)?.takeIf { it.length == 10 },
            pageUrl = o.str("pageUrl") ?: o.str("html_url") ?: WindyLinks.RELEASES,
            apkUrl = apk?.str("browser_download_url"),
            apkSize = apk?.strOrNumber("size")?.toLongOrNull(),
            apkDigest = apk?.str("digest"),
            versionCode = o.strOrNumber("versionCode")?.toIntOrNull(),
        )
    }

    /** Keep the release that should be offered. Equal versions prefer the one that has an APK. */
    fun prefer(a: ReleaseInfo?, b: ReleaseInfo?): ReleaseInfo? {
        if (a == null) return b
        if (b == null) return a
        val code = when {
            a.versionCode != null && b.versionCode != null -> a.versionCode.compareTo(b.versionCode)
            else -> 0
        }
        if (code != 0) return if (code > 0) a else b
        val name = AppVersion.compare(a.version, b.version)
        if (name != 0) return if (name > 0) a else b
        return if (a.apkUrl != null) a else b
    }

    private fun normalizeAsset(asset: JsonObject): JsonObject = buildJsonObject {
        for ((k, v) in asset) put(k, v)
        if (asset.str("browser_download_url") == null) asset.str("url")?.let { put("browser_download_url", it) }
        if (asset.str("digest") == null) {
            asset.str("sha256")?.let { sha ->
                put("digest", if (sha.startsWith("sha256:")) sha else "sha256:$sha")
            }
        }
    }

    /**
     * 本机支持某个架构、发布里又有这个架构的专用包时取专用包(更小);否则取全架构包。
     * 只有别的架构的专用包时不取(装不上),这时打开发布页。
     */
    private fun pickApk(assets: List<JsonObject>, deviceAbis: List<String>): JsonObject? {
        val apks = assets.filter { it.str("name")?.endsWith(".apk", ignoreCase = true) == true }
        fun named(suffix: String) = apks.firstOrNull { it.str("name")!!.endsWith("-$suffix.apk", ignoreCase = true) }
        val forDevice = deviceAbis.firstNotNullOfOrNull { abi -> ABI_APK_SUFFIX[abi]?.let(::named) }
        val universal = apks.firstOrNull { a -> ABI_APK_SUFFIX.values.none { a.str("name")!!.endsWith("-$it.apk", ignoreCase = true) } }
        return forDevice ?: universal
    }

    /** 存盘用:记下最近一次查到的版本,下次打开 App 时红点还在。 */
    fun toJson(r: ReleaseInfo): JsonObject = buildJsonObject {
        put("version", r.version)
        put("name", r.name)
        put("notes", r.notes)
        r.date?.let { put("date", it) }
        put("pageUrl", r.pageUrl)
        r.apkUrl?.let { put("apkUrl", it) }
        r.apkSize?.let { put("apkSize", it) }
        r.apkDigest?.let { put("apkDigest", it) }
        r.versionCode?.let { put("versionCode", it) }
    }

    fun fromJson(o: JsonObject): ReleaseInfo? = runCatching {
        ReleaseInfo(
            version = o.str("version")!!, name = o.str("name") ?: o.str("version")!!, notes = o.str("notes").orEmpty(),
            date = o.str("date"), pageUrl = o.str("pageUrl") ?: WindyLinks.RELEASES, apkUrl = o.str("apkUrl"),
            apkSize = o.strOrNumber("apkSize")?.toLongOrNull(), apkDigest = o.str("apkDigest"),
            versionCode = o.strOrNumber("versionCode")?.toIntOrNull(),
        )
    }.getOrNull()

    private fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
    private fun JsonObject.strOrNumber(key: String): String? = (this[key] as? JsonPrimitive)?.content
}
