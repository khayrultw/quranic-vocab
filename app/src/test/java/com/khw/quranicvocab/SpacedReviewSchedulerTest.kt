package com.khw.quranicvocab

import com.khw.quranicvocab.domain.SpacedReviewScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpacedReviewSchedulerTest {
    @Test
    fun firstSuccessfulRecallIsDueTomorrow() {
        val now = 1_000L

        val schedule = SpacedReviewScheduler.successful(0, now)

        assertEquals(1, schedule.repetitions)
        assertEquals(now + 24L * 60L * 60L * 1000L, schedule.dueAtEpochMillis)
    }

    @Test
    fun scheduleGrowsAndCapsAtThirtyDays() {
        assertEquals(2, SpacedReviewScheduler.successful(1, 0).repetitions)
        assertEquals(3L * 24L * 60L * 60L * 1000L, SpacedReviewScheduler.successful(1, 0).dueAtEpochMillis)
        assertEquals(30L * 24L * 60L * 60L * 1000L, SpacedReviewScheduler.successful(20, 0).dueAtEpochMillis)
    }

    @Test
    fun failedRecallReturnsToTheCurrentSession() {
        val schedule = SpacedReviewScheduler.failed(1_000L)

        assertEquals(0, schedule.repetitions)
        assertNull(schedule.dueAtEpochMillis)
    }
}
