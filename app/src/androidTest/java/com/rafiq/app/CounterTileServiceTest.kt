package com.rafiq.app

import android.content.ComponentName
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith

/** The tile is put into Quick Settings and clicked there, by the system, as a tap of the user's is. */
@RunWith(AndroidJUnit4::class)
class CounterTileServiceTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val tile = ComponentName(context, CounterTileService::class.java).flattenToString()

    @Test
    fun aClickOnTheTileCounts() {
        val controller = onMainThread { (context.applicationContext as RafiqApplication).tasbeeh }
        awaitThat("the count read") { onMainThread { controller.count } != null }
        val before = checkNotNull(onMainThread { controller.count })
        try {
            shell("cmd statusbar add-tile $tile")
            shell("cmd statusbar expand-settings")

            // The system takes a moment to bind a tile just added, so the click is repeated until it lands.
            val deadline = SystemClock.elapsedRealtime() + LanguageTestSupport.TIMEOUT_MS * 2
            while (onMainThread { controller.count } == before) {
                check(SystemClock.elapsedRealtime() < deadline) { "the tile did not count" }
                shell("cmd statusbar click-tile $tile")
                SystemClock.sleep(CLICK_EVERY_MS)
            }
        } finally {
            shell("cmd statusbar collapse")
            shell("cmd statusbar remove-tile $tile")
        }
    }

    private companion object {
        const val CLICK_EVERY_MS = 2_000L
    }
}
