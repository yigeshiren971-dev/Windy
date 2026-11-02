package com.windy.app.about

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateCheckerTest {
    @get:Rule val tmp = TemporaryFolder()

    private val server = MockWebServer()
    private var github: MockResponse = MockResponse().setResponseCode(500)
    private val hits = mutableListOf<String>()
    private var clock = 1_000_000_000L

    @Before
    fun start() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                hits += request.path.orEmpty()
                return github
            }
        }
        server.start()
    }

    @After
    fun stop() = server.shutdown()

    private fun checker(
        current: String = "0.1.0",
        updatesEnabled: Boolean = true,
        publicFeed: String = "",
        versionCode: Int = 0,
        deviceAbis: List<String> = emptyList(),
    ) = UpdateChecker(
        tmp.root.resolve("update.json"), current,
        releaseApi = server.url("/api").toString(),
        now = { clock },
        deviceAbis = deviceAbis,
        updatesEnabled = updatesEnabled,
        publicFeed = publicFeed,
        currentVersionCode = versionCode,
    )

    private fun release(tag: String) =
        MockResponse().setBody("""{"tag_name":"$tag","name":"Windy $tag","body":"- 新东西","html_url":"https://github.com/YOUR_ORG/Windy/releases/tag/$tag","assets":[]}""")

    @Test
    fun newerReleaseFromGitHubShowsUpdate() = runTest {
        github = release("v0.2.0")
        val c = checker()
        c.check(manual = true)
        val s = c.state.value
        assertEquals(CheckStatus.Done, s.status)
        assertEquals("0.2.0", s.update?.version)
        assertTrue(s.hasUpdate)
        assertEquals(1, s.manualRounds)
        assertEquals(listOf("/api"), hits)
        val req = server.takeRequest()
        assertEquals("application/vnd.github+json", req.getHeader("Accept"))
        assertTrue(req.getHeader("User-Agent")!!.startsWith("Windy/"))
    }

    @Test
    fun sameVersionIsUpToDate() = runTest {
        github = release("v0.1.0")
        val c = checker()
        c.check(manual = true)
        assertEquals(CheckStatus.Done, c.state.value.status)
        assertNull(c.state.value.update)
        assertEquals("0.1.0", c.state.value.latest?.version)
    }

    /** GitHub 限流(403)就是这次没查到:只问 GitHub 一次,不去别处找。 */
    @Test
    fun gitHubRateLimitIsAFailure() = runTest {
        github = MockResponse().setResponseCode(403).setBody("""{"message":"API rate limit exceeded"}""")
        val c = checker()
        c.check(manual = true)
        assertEquals(listOf("/api"), hits)
        assertEquals(CheckStatus.Failed, c.state.value.status)
        assertNull(c.state.value.update)
    }

    @Test
    fun manualFailureIsReported() = runTest {
        val c = checker()
        c.check(manual = true)
        assertEquals(CheckStatus.Failed, c.state.value.status)
        assertEquals(1, c.state.value.manualRounds)
        assertNull(c.state.value.update)
    }

    /** 自动检查失败不改界面上的状态;每次打开都查,只挡住两分钟内连着来的。 */
    @Test
    fun autoCheckIsSilentAndRunsOnEveryOpenButNotInBursts() = runTest {
        val c = checker()
        assertTrue(c.autoCheck())
        assertEquals(CheckStatus.Idle, c.state.value.status)
        assertEquals(0, c.state.value.manualRounds)
        val before = hits.size
        clock += UpdateSchedule.MIN_GAP_MS - 1
        assertFalse(c.autoCheck())
        assertEquals(before, hits.size)
        clock += 1
        github = release("v0.2.0")
        assertTrue(c.autoCheck())
        assertEquals("0.2.0", c.state.value.update?.version)
        assertEquals(CheckStatus.Idle, c.state.value.status)
    }

    /** 查到的版本存盘:重开 App 不联网也有红点;装上新版后红点消失;上次自动检查的时间也记着。 */
    @Test
    fun foundUpdateSurvivesRestart() = runTest {
        github = release("v0.2.0")
        checker().autoCheck()
        github = MockResponse().setResponseCode(500)

        val again = checker()
        again.load()
        assertEquals("0.2.0", again.state.value.update?.version)
        assertFalse("just checked", again.autoCheck())

        val upgraded = checker(current = "0.2.0")
        upgraded.load()
        assertNull(upgraded.state.value.update)
        assertNotNull(upgraded.state.value.latest)
    }

    /** 同时进来的两次自动检查(查还没完)只真的查一次;隔十分钟再打开照样查。 */
    @Test
    fun concurrentAutoChecksHitGitHubOnce() = runTest {
        github = release("v0.2.0")
        val c = checker()
        val ran = listOf(async { c.autoCheck() }, async { c.autoCheck() }).awaitAll()
        assertEquals(1, ran.count { it })
        assertEquals(1, hits.size)
        clock += 10 * 60 * 1000L
        assertTrue(c.autoCheck())
        assertEquals(2, hits.size)
    }

    @Test
    fun disabledUpdatesDoNotContactTheNetwork() = runTest {
        github = release("v9.9.9")
        val c = checker(updatesEnabled = false)
        assertFalse(c.autoCheck())
        c.check(manual = true)
        assertEquals(CheckStatus.Done, c.state.value.status)
        assertNull(c.state.value.update)
        assertTrue(hits.isEmpty())
    }

    /** GitHub 不可达(私有仓库 404)时改读公开清单;versionCode 更大也算有更新。 */
    @Test
    fun publicManifestUsedWhenGitHubFails() = runTest {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                hits += request.path.orEmpty()
                return when (request.path) {
                    "/api" -> MockResponse().setResponseCode(404)
                    "/latest.json" -> MockResponse().setBody(
                        """{"version":"1.0.8","versionCode":40,"notes":"修复","pageUrl":"https://github.com/yigeshiren971-dev/Windy/releases/tag/v1.0.8","assets":[{"name":"Windy-v1.0.8-arm64.apk","url":"https://github.com/yigeshiren971-dev/Windy/releases/download/v1.0.8/Windy-v1.0.8-arm64.apk","sha256":"abc"}]}""",
                    )
                    else -> MockResponse().setResponseCode(500)
                }
            }
        }
        val c = checker(
            current = "1.0.7", publicFeed = server.url("/latest.json").toString(), versionCode = 35,
            deviceAbis = listOf("arm64-v8a"),
        )
        assertTrue(c.autoCheck())
        assertEquals("1.0.8", c.state.value.update?.version)
        assertEquals(40, c.state.value.update?.versionCode)
        assertEquals(
            "https://github.com/yigeshiren971-dev/Windy/releases/download/v1.0.8/Windy-v1.0.8-arm64.apk",
            c.state.value.update?.apkUrl,
        )
        assertEquals(listOf("/api", "/latest.json"), hits)
    }

    @Test
    fun versionCodeAloneMakesAReleaseNewer() = runTest {
        github = MockResponse().setBody(
            """{"version":"1.0.7","versionCode":36,"pageUrl":"https://github.com/yigeshiren971-dev/Windy/releases/tag/v1.0.7","assets":[]}""",
        )
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                hits += request.path.orEmpty()
                return if (request.path == "/api") MockResponse().setResponseCode(404) else github
            }
        }
        val c = checker(current = "1.0.7", publicFeed = server.url("/feed").toString(), versionCode = 35)
        c.check(manual = true)
        assertEquals(36, c.state.value.update?.versionCode)
        assertTrue(c.state.value.hasUpdate)
    }

    @Test
    fun scheduleRules() {
        assertTrue(UpdateSchedule.due(null, 5))
        assertFalse(UpdateSchedule.due(1_000, 1_000 + UpdateSchedule.MIN_GAP_MS - 1))
        assertTrue(UpdateSchedule.due(1_000, 1_000 + UpdateSchedule.MIN_GAP_MS))
        assertTrue("clock moved back", UpdateSchedule.due(10_000, 5_000))
    }
}
