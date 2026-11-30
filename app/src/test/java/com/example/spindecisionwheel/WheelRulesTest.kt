package com.example.spindecisionwheel

import com.example.spindecisionwheel.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WheelRulesTest {
    @Test
    fun stopAngleCentersEverySliceFromCurrentRotation() {
        for (count in 2..24) {
            for (index in 0 until count) {
                val current = 127.5f
                val target = stopAngle(current, index, count)
                val center = (index + 0.5f) * (360f / count)
                assertEquals(0f, (target + center + 180f) % 360f - 180f, 0.001f)
                assertTrue(target - current in 1440f..1800f)
            }
        }
    }

    @Test
    fun entriesWithDuplicateLabelsAreIndependent() {
        assertEquals(listOf("Coffee", "Coffee"), parseOptions(" Coffee \r\n \r\n Coffee "))
        val wheel = Wheel("test", "Test", listOf(Entry("one", "Coffee"), Entry("two", "Coffee")))
        assertEquals(listOf(Entry("two", "Coffee")), wheel.withoutEntry("one").entries)
    }
}
