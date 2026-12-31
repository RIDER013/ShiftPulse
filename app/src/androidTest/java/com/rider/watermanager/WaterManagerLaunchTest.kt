package com.rider.watermanager

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WaterManagerLaunchTest {
    @Test
    fun mainActivityLaunchesAndRemainsResumed() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assert(activity.isFinishing.not()) { "MainActivity unexpectedly finished during launch." }
                assert(activity.window.decorView.isShown) { "MainActivity window is not visible." }
            }
        }
    }
}
