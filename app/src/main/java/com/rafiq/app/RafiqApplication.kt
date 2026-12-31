package com.rafiq.app

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.rafiq.app.core.data.content.openBundledContent
import com.rafiq.app.core.data.userdata.openTasbeehStore
import com.rafiq.app.core.domain.content.Library
import com.rafiq.app.core.domain.tasbeeh.TasbeehController
import java.util.UUID
import java.util.concurrent.Executors

/**
 * Manual dependency injection (plan section 6). The controller belongs to the process, not to an activity: the
 * count in memory survives the recreation that a language switch or a rotation causes.
 */
class RafiqApplication : Application() {
    private val lazyTasbeeh = lazy { createTasbeeh() }
    val tasbeeh: TasbeehController get() = lazyTasbeeh.value

    private val bundledLibrary by lazy { openBundledContent(this)?.let(::Library) }

    /** Set by an instrumented test, which brings its own content.db instead of the bundled one. */
    internal var testLibrary: Library? = null

    /** Null when there is no content to show. Its calls block, so screens read it off the main thread. */
    val library: Library? get() = testLibrary ?: bundledLibrary

    internal val reminders by lazy { ReminderScheduler(this) }

    /** Does nothing when the counter was never opened, so leaving the app never creates the database. */
    fun flushTasbeeh() {
        if (lazyTasbeeh.isInitialized()) tasbeeh.flush()
    }

    private fun createTasbeeh(): TasbeehController {
        val io = Executors.newSingleThreadExecutor()
        val main = Handler(Looper.getMainLooper())
        return TasbeehController(
            store = openTasbeehStore(this),
            defaultKey = DEFAULT_DHIKR_KEY,
            clock = System::currentTimeMillis,
            newId = { UUID.randomUUID().toString() },
            runIo = { task -> io.execute(task) },
            postMain = { delayMillis, task ->
                val runnable = Runnable { task() }
                main.postDelayed(runnable, delayMillis)
                val cancel: () -> Unit = { main.removeCallbacks(runnable) }
                cancel
            },
            onError = { Log.e("RafiqTasbeeh", "user.db access failed, will retry", it) },
        )
    }

    private companion object {
        /**
         * The key of the plain counter, tied to no text in content.db. It is stored in user rows, so changing it
         * after real use needs a migration.
         */
        const val DEFAULT_DHIKR_KEY = "free"
    }
}
