package com.example

import com.example.model.MovementType
import com.example.physics.HorologyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class HorologyEngineTest {

    private fun epochFor(hour: Int, minute: Int, second: Int, millis: Int): Long {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(2026, Calendar.MAY, 15, hour, minute, second)
            set(Calendar.MILLISECOND, millis)
        }
        return cal.timeInMillis
    }

    @Test
    fun springDrive_movesContinuously() {
        val t1 = epochFor(10, 10, 30, 0)
        val t2 = epochFor(10, 10, 30, 500)
        val a1 = HorologyEngine.computeAngles(t1, MovementType.SPRING_DRIVE)
        val a2 = HorologyEngine.computeAngles(t2, MovementType.SPRING_DRIVE)

        assertEquals(180f, a1.secondDegrees, 0.05f)
        assertEquals(183f, a2.secondDegrees, 0.05f)
    }

    @Test
    fun quartzStep_hasPhysicalOvershootAndSettles() {
        val settled = HorologyEngine.computeAngles(
            epochFor(10, 10, 15, 700),
            MovementType.QUARTZ_STEP,
        )
        assertEquals(90f, settled.secondDegrees, 0.1f)

        // Check mid-transition for overshoot above 90 degrees
        val curve = HorologyEngine.sampleStepCurve(
            MovementType.QUARTZ_STEP,
            overshootFactor = 0.7f,
            dampingFactor = 0.35f,
            samples = 60,
        )
        assertTrue("Quartz step curve should overshoot target 1.0", curve.maxOrNull()!! > 1.02f)
        assertEquals(1.0f, curve.last(), 0.05f)
    }

    @Test
    fun swissRailway_pausesAtTwelveAfter58Point5Seconds() {
        val running = HorologyEngine.computeAngles(
            epochFor(12, 30, 29, 250),
            MovementType.SWISS_RAILWAY,
        )
        assertFalse(running.isPausedAtTwelve)
        assertEquals(180f, running.secondDegrees, 0.5f)

        val held = HorologyEngine.computeAngles(
            epochFor(12, 30, 59, 0),
            MovementType.SWISS_RAILWAY,
        )
        assertTrue(held.isPausedAtTwelve)
        assertEquals(0f, held.secondDegrees, 0.001f)
    }

    @Test
    fun hiBeat_ticksEightTimesPerSecond() {
        val b0 = HorologyEngine.computeAngles(epochFor(3, 0, 10, 0), MovementType.HI_BEAT)
        val b1 = HorologyEngine.computeAngles(epochFor(3, 0, 10, 130), MovementType.HI_BEAT)
        val b2 = HorologyEngine.computeAngles(epochFor(3, 0, 10, 260), MovementType.HI_BEAT)

        assertTrue("Beat index should increment every 125ms", b1.beatIndex == b0.beatIndex + 1)
        assertTrue("Beat index should increment again after 125ms", b2.beatIndex == b1.beatIndex + 1)
    }
}
