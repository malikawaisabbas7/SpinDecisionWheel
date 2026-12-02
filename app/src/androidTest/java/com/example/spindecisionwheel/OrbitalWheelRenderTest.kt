package com.example.spindecisionwheel

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.activity.ComponentActivity
import androidx.test.platform.app.InstrumentationRegistry
import com.example.spindecisionwheel.model.Entry
import com.example.spindecisionwheel.model.stopAngle
import com.example.spindecisionwheel.ui.wheel.WheelCanvas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class OrbitalWheelRenderTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun drawsSupportedCountsWithFixedPointerAndDistinctWinner() {
        val count = mutableIntStateOf(1)
        val phase = mutableIntStateOf(0)
        compose.setContent {
            val entries = List(count.intValue) { Entry("entry-$it", "A long duplicate option label") }
            WheelCanvas(entries, { if (phase.intValue == 0) 0f else stopAngle(0f, 0, entries.size) },
                80.dp, entries.first().id.takeIf { phase.intValue == 2 },
                Modifier.size(300.dp).testTag("orbital-wheel"))
        }
        val wheel = compose.onNodeWithTag("orbital-wheel")
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        fun colors(): Pair<Int, Int> {
            val bounds = wheel.fetchSemanticsNode().boundsInWindow
            val position = IntArray(2)
            val windowPosition = IntArray(2)
            compose.runOnIdle {
                compose.activity.window.decorView.getLocationOnScreen(position)
                compose.activity.window.decorView.getLocationInWindow(windowPosition)
            }
            val x = bounds.center.x.toInt() + position[0] - windowPosition[0]
            val y = bounds.top.toInt() + position[1] - windowPosition[1]
            val bitmap = checkNotNull(automation.takeScreenshot())
            return try {
                bitmap.getPixel(x, y + (bounds.height * .11f).toInt()) to
                    bitmap.getPixel(x, y + (bounds.height * .19f).toInt())
            } finally {
                bitmap.recycle()
            }
        }
        for (size in listOf(1, 2, 3, 4, 6, 8, 9, 10, 12)) {
            compose.runOnIdle { count.intValue = size; phase.intValue = 0 }
            compose.waitUntil(10_000) {
                val pointer = colors().first
                android.graphics.Color.blue(pointer) > android.graphics.Color.red(pointer) + 20
            }
            val initial = colors()
            compose.runOnIdle { phase.intValue = 1 }
            automation.waitForIdle(200, 5_000)
            val rotated = colors()
            assertEquals("Pointer moved at $size entries", initial.first, rotated.first)
            compose.runOnIdle { phase.intValue = 2 }
            compose.waitUntil(10_000) { colors().second != rotated.second }
            val selected = colors()
            assertNotEquals("No winner highlight under the pointer at $size entries", rotated.second, selected.second)
        }
    }
}
