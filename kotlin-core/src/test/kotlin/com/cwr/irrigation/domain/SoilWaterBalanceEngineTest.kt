package com.cwr.irrigation.domain

import com.cwr.irrigation.domain.engine.SoilWaterBalanceEngine
import com.cwr.irrigation.domain.model.Crop
import com.cwr.irrigation.domain.model.DailyWaterInput
import com.cwr.irrigation.domain.model.FieldProfile
import com.cwr.irrigation.domain.model.IrrigationProfile
import com.cwr.irrigation.domain.model.SoilAnalysis
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class SoilWaterBalanceEngineTest {
    @Test
    fun calculatesTawRawAndDailyStorage() {
        val profile = FieldProfile(
            fieldId = "field-1",
            name = "اختبار",
            area = 1.0,
            crop = Crop("wheat", "القمح", 0.4, 1.06, 0.82, 15, 30, 35, 100),
            seasonStart = LocalDate.of(2026, 11, 15),
            soil = SoilAnalysis(rootDepthCm = 60.0, fieldCapacityPct = 28.0, wiltingPointPct = 14.0, mad = 0.5),
            irrigation = IrrigationProfile(coverageCoefficient = 1.0, efficiency = 0.65)
        )
        val result = SoilWaterBalanceEngine().simulate(
            profile,
            listOf(DailyWaterInput(LocalDate.of(2026, 11, 15), etcMm = 5.0, rainMm = 0.0))
        )
        assertEquals(84.0, result.tawMm)
        assertEquals(42.0, result.rawMm)
        assertEquals(79.0, result.finalStorageMm)
    }
}
