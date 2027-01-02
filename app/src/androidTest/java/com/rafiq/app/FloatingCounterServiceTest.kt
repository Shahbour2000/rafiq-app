package com.rafiq.app

import android.app.ActivityManager
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.inspector.WindowInspector
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The floating counter's service and window, started the way the button starts it. The window itself can be
 * looked for from Android 10 (API 29); below it only the service is checked.
 */
@RunWith(AndroidJUnit4::class)
class FloatingCounterServiceTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val service = Intent(context, FloatingCounterService::class.java)

    @After
    fun stop() {
        context.stopService(service)
        shell("appops set ${context.packageName} SYSTEM_ALERT_WINDOW default")
    }

    private fun allowOverlay() {
        shell("appops set ${context.packageName} SYSTEM_ALERT_WINDOW allow")
        val deadline = SystemClock.elapsedRealtime() + LanguageTestSupport.TIMEOUT_MS
        while (!Settings.canDrawOverlays(context) && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(50)
        assumeTrue("the overlay could not be allowed", Settings.canDrawOverlays(context))
    }

    /** An app is still told about its own services. */
    @Suppress("DEPRECATION")
    private fun running() = context.getSystemService(ActivityManager::class.java)
        .getRunningServices(Int.MAX_VALUE)
        .firstOrNull { it.service.className == FloatingCounterService::class.java.name }

    /** Null where the windows cannot be listed. */
    private fun windows(): Int? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        onMainThread { WindowInspector.getGlobalWindowViews().count { it is DragToMoveLayout } }
    } else {
        null
    }

    private fun awaitShown() {
        awaitThat("the service in the foreground") { running()?.foreground == true }
        awaitThat("one window") { windows().let { it == null || it == 1 } }
    }

    private fun awaitGone() {
        awaitThat("the service gone") { running() == null }
        awaitThat("no window") { windows().let { it == null || it == 0 } }
    }

    @Test
    fun askedForItShowsOneWindowAndStoppingRemovesIt() {
        allowOverlay()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { FloatingCounterService.show(it) }
            awaitShown()

            // A second tap on the button adds nothing.
            scenario.onActivity { FloatingCounterService.show(it) }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            SystemClock.sleep(SETTLE_MS)
            windows()?.let { assertEquals(1, it) }

            context.stopService(service)
            awaitGone()
        }
    }

    @Test
    fun aStartThatIsNotTheButtonsEndsIt() {
        allowOverlay()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { FloatingCounterService.show(it) }
            awaitShown()

            scenario.onActivity { it.startService(service) }

            awaitGone()
        }
    }

    @Test
    fun withoutTheOverlayNothingIsShownAndTheAppStays() {
        assumeFalse(Settings.canDrawOverlays(context))
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { FloatingCounterService.show(it) }
            // Long enough for the system to object had the service not gone to the foreground first.
            SystemClock.sleep(SETTLE_MS)

            assertNull(running())
            windows()?.let { assertEquals(0, it) }
        }
    }

    private companion object {
        const val SETTLE_MS = 2_000L
    }
}
