package com.cwr.irrigation.domain.engine

import com.cwr.irrigation.domain.model.DailyWaterInput
import com.cwr.irrigation.domain.model.FieldProfile
import com.cwr.irrigation.domain.model.SoilWaterDay
import com.cwr.irrigation.domain.model.SoilWaterSimulation
import kotlin.math.max
import kotlin.math.min

class SoilWaterBalanceEngine {
    fun simulate(profile: FieldProfile, inputs: List<DailyWaterInput>): SoilWaterSimulation {
        val soil = profile.soil
        val depth = soil.rootDepthCm
        val fc = soil.fieldCapacityPct
        val wp = soil.wiltingPointPct
        val mad = soil.mad
        if (depth == null || fc == null || wp == null || mad == null) {
            return SoilWaterSimulation(null, null, null, null, emptyList(), "أكمل عمق الجذور وFC وWP وMAD")
        }
        if (depth <= 0.0 || fc < wp || mad !in 0.0..1.0) {
            return SoilWaterSimulation(null, null, null, null, emptyList(), "تحقق من عمق الجذور وFC وWP وMAD")
        }
        val taw = (fc - wp) * depth * 0.1
        val raw = taw * mad
        val coverage = profile.irrigation.coverageCoefficient
        if (coverage !in 0.0..1.0) {
            return SoilWaterSimulation(taw, raw, null, null, emptyList(), "معامل التغطية يجب أن يكون بين 0 و1")
        }
        val efficiency = profile.irrigation.efficiency?.takeIf { it in 0.0..1.0 } ?: 1.0
        var storage = when {
            profile.irrigation.carryoverStorageMm != null -> profile.irrigation.carryoverStorageMm.coerceIn(0.0, taw)
            profile.irrigation.initialDeficitMm != null -> (taw - profile.irrigation.initialDeficitMm).coerceIn(0.0, taw)
            else -> taw
        }
        val initialStorage = storage
        val rows = inputs.map { input ->
            val demand = (input.etcMm ?: 0.0) * coverage
            val rain = max(0.0, input.rainMm)
            val effectiveRain = min(rain, max(0.0, taw - storage))
            val irrigationEffective = min(max(0.0, input.actualIrrigationMm) * efficiency, max(0.0, taw - storage - effectiveRain))
            storage = (storage + effectiveRain + irrigationEffective - demand).coerceIn(0.0, taw)
            val depletion = taw - storage
            SoilWaterDay(
                input = input,
                soilWaterMm = storage,
                effectiveRainMm = effectiveRain,
                irrigationEffectiveMm = irrigationEffective,
                depletionMm = depletion,
                moisturePct = (storage / taw * 100.0).coerceIn(0.0, 100.0),
                madReached = depletion >= raw
            )
        }
        return SoilWaterSimulation(taw, raw, initialStorage, rows.lastOrNull()?.soilWaterMm ?: initialStorage, rows)
    }
}
