package com.cwr.irrigation.domain

import com.cwr.irrigation.domain.engine.CropCoefficientEngine
import com.cwr.irrigation.domain.model.Crop
import com.cwr.irrigation.domain.model.CropStage
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CropCoefficientEngineTest {
    private val barley = Crop("barley", "الشعير", 0.40, 1.05, 0.72, 15, 30, 35, 100)
    private val start = LocalDate.of(2026, 11, 15)
    private val engine = CropCoefficientEngine()

    @Test
    fun firstDayUsesInitialKc() {
        val result = engine.calculate(barley, start, start)
        assertEquals(CropStage.L1_INITIAL, result.stage)
        assertEquals(0.40, result.kc)
    }

    @Test
    fun developmentStageInterpolatesKc() {
        val result = engine.calculate(barley, start, start.plusDays(15))
        assertEquals(CropStage.L2_DEVELOPMENT, result.stage)
        assertEquals(0.4216666666666667, result.kc)
    }

    @Test
    fun afterSeasonDoesNotProduceEtcInput() {
        val result = engine.calculate(barley, start, start.plusDays(barley.seasonLengthDays.toLong()))
        assertEquals(CropStage.POST_SEASON, result.stage)
        assertNull(result.kc)
    }
}
