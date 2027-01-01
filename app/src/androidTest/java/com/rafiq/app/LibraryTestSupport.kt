package com.rafiq.app

import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.content.openContentStore
import com.rafiq.app.core.domain.content.Library
import org.junit.rules.ExternalResource

private const val DATABASE = "content-test.db"

/**
 * Gives the app the synthetic content.db before the activity starts. The asset is built by
 * `tools/build_content.py content/schema/fixtures/valid/library.json` into src/androidTest/assets.
 */
internal class FixtureLibraryRule : ExternalResource() {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrumentation.targetContext.applicationContext as RafiqApplication

    override fun before() {
        app.deleteDatabase(DATABASE)
        app.testLibrary = Library(
            openContentStore(app, DATABASE) { instrumentation.context.assets.open("content-fixture.db") },
        )
    }

    override fun after() {
        app.testLibrary = null
        app.deleteDatabase(DATABASE)
    }
}
