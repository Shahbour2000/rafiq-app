package com.rafiq.app

import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry

/** Steps shared by the tests of what ties Rafiq to Android. */

/** Runs an adb shell command and returns when it has finished. */
internal fun shell(command: String): String {
    val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
    return ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes().decodeToString() }
}

/** For what happens outside the test's thread and outside Compose. */
internal fun awaitThat(what: String, condition: () -> Boolean) {
    val deadline = SystemClock.elapsedRealtime() + LanguageTestSupport.TIMEOUT_MS
    while (!condition()) {
        check(SystemClock.elapsedRealtime() < deadline) { "timed out: $what" }
        SystemClock.sleep(50)
    }
}

internal fun <T> onMainThread(block: () -> T): T {
    var result: Result<T>? = null
    InstrumentationRegistry.getInstrumentation().runOnMainSync { result = runCatching(block) }
    return result!!.getOrThrow()
}
