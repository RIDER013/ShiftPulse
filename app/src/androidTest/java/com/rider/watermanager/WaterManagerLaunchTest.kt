package com.rider.watermanager

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WaterManagerLaunchTest {
    @Test
    fun mainActivityLaunchesAndRemainsResumed() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(
                    "MainActivity unexpectedly finished during launch.",
                    activity.isFinishing
                )
                assertTrue(
                    "MainActivity window is not visible.",
                    activity.window.decorView.isShown
                )
                assertTrue(
                    "MainActivity did not reach RESUMED state.",
                    scenario.state == Lifecycle.State.RESUMED
                )
            }
        }
    }

    @Test
    fun mainActivitySurvivesActivityRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.recreate()
            scenario.onActivity { activity ->
                assertFalse(
                    "MainActivity finished after recreation.",
                    activity.isFinishing
                )
                assertTrue(
                    "Recreated MainActivity window is not visible.",
                    activity.window.decorView.isShown
                )
                assertTrue(
                    "Recreated MainActivity did not reach RESUMED state.",
                    scenario.state == Lifecycle.State.RESUMED
                )
            }
        }
    }
}
