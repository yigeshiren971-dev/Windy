package com.windy.app.about

import okhttp3.HttpUrl.Companion.toHttpUrl
import java.io.File
import java.security.MessageDigest

/** 更新包没通过校验时为什么拒绝;界面按这个给出不同的说明。 */
class ApkRejected(val reason: Reason) : Exception(reason.name) {
    enum class Reason {
        /** 大小、SHA-256 对不上,或者根本读不出安装包。 */
        Corrupt,
        /** 不是 Windy,或者版本不比已装的新。 */
        NotNewer,
        /** 签名证书和已装的 Windy 不同。 */
        Signer,
    }
}

/**
 * 下载地址只接受官方仓库的 HTTPS 发布附件。之后的跳转(到 GitHub 的附件存储)由系统下载服务处理、我们管不到,
 * 所以下载完的文件一律再验:大小与 SHA-256(发布元数据给了才验)、包名、版本号、签名证书。
 */
internal object ApkIntegrity {
    private val official = "${WindyLinks.RELEASES}/download/".toHttpUrl()

    fun requireOfficialUrl(url: String) {
        if (!WindyLinks.UPDATES_ENABLED) throw IllegalArgumentException("in-app updates are disabled")
        val parsed = url.toHttpUrl()
        require(parsed.isHttps && parsed.port == 443)
        require(parsed.username.isEmpty() && parsed.password.isEmpty())
        require(parsed.encodedPath.endsWith(".apk", ignoreCase = true))
        if (isGithubRelease(parsed) || isFeedHostApk(parsed)) return
        throw IllegalArgumentException("untrusted apk url")
    }

    /** GitHub release asset for this repo: releases/download, file name ending in .apk. */
    private fun isGithubRelease(parsed: okhttp3.HttpUrl): Boolean =
        parsed.host.equals(official.host, ignoreCase = true) &&
            parsed.encodedPath.startsWith(official.encodedPath)

    /**
     * APKs hosted next to [WindyLinks.PUBLIC_UPDATE_FEED].
     * `raw.githubusercontent.com` and gist hosts also serve other repos, so the path must
     * name this repository. Any other feed host is the publisher's own public file host.
     */
    private fun isFeedHostApk(parsed: okhttp3.HttpUrl): Boolean {
        val feed = runCatching { WindyLinks.PUBLIC_UPDATE_FEED.toHttpUrl() }.getOrNull() ?: return false
        if (!parsed.host.equals(feed.host, ignoreCase = true)) return false
        if (parsed.host.equals("raw.githubusercontent.com", ignoreCase = true) ||
            parsed.host.equals("gist.githubusercontent.com", ignoreCase = true)
        ) {
            return parsed.encodedPath.contains("/yigeshiren971-dev/Windy/")
        }
        return true
    }

    /** 给了摘要就必须是 sha256 且对得上;别的写法也算对不上,不放过。 */
    fun verify(file: File, size: Long?, digest: String?) {
        corruptUnless(file.isFile && file.length() > 0)
        if (size != null) corruptUnless(file.length() == size)
        if (digest != null) {
            corruptUnless(digest.matches(Regex("sha256:[0-9a-fA-F]{64}")))
            corruptUnless(sha256(file).equals(digest.substringAfter(':'), ignoreCase = true))
        }
    }

    /**
     * 新包的签名证书(各证书 SHA-256)要和已装的一致;新包轮换过签名时,已装的证书要在它的签名历史里。
     * 系统安装器也会拦,这里提前拦下是为了给出说得清的提示。
     */
    fun requireSameSigner(installed: Set<String>, archive: Set<String>, archiveHistory: Set<String>) {
        if (installed.isEmpty() || archive.isEmpty()) throw ApkRejected(ApkRejected.Reason.Signer)
        if (archive != installed && !archiveHistory.containsAll(installed)) throw ApkRejected(ApkRejected.Reason.Signer)
    }

    fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).hex()

    private fun sha256(file: File): String {
        val sha = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                sha.update(buffer, 0, count)
            }
        }
        return sha.digest().hex()
    }

    private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }

    private fun corruptUnless(ok: Boolean) {
        if (!ok) throw ApkRejected(ApkRejected.Reason.Corrupt)
    }
}
