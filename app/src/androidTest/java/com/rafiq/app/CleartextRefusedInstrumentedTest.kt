package com.rafiq.app

import android.security.NetworkSecurityPolicy
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Plan 15: what Android itself will enforce on the app. The app asks for no network permission, so a request would
 * fail for that reason alone and prove nothing; the policy is asked instead.
 */
@RunWith(AndroidJUnit4::class)
class CleartextRefusedInstrumentedTest {

    @Test
    fun cleartextIsRefusedForEveryHost() {
        val policy = NetworkSecurityPolicy.getInstance()

        assertFalse(policy.isCleartextTrafficPermitted)
        assertFalse(policy.isCleartextTrafficPermitted("example.invalid"))
    }
}
