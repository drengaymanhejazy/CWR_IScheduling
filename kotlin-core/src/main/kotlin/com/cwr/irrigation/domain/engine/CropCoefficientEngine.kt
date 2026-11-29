package com.cwr.irrigation.domain.engine

import com.cwr.irrigation.domain.model.Crop
import com.cwr.irrigation.domain.model.CropStage
import com.cwr.irrigation.domain.model.KcResult
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Kc المحلي: يطابق منطق المنصة الحالية مع إبقاء ما بعد الموسم بلا ETc. */
class CropCoefficientEngine {
    fun calculate(crop: Crop, seasonStart: LocalDate, targetDate: LocalDate): KcResult {
        val day = ChronoUnit.DAYS.between(seasonStart, targetDate)
        if (day < 0) return KcResult(null, CropStage.BEFORE_SEASON, day)

        var remaining = day.toInt()
        if (remaining < crop.l1Days) return KcResult(crop.kcIni, CropStage.L1_INITIAL, day)
        remaining -= crop.l1Days

        if (remaining < crop.l2Days) {
            val ratio = (remaining + 1.0) / crop.l2Days
            return KcResult(lerp(crop.kcIni, crop.kcMid, ratio), CropStage.L2_DEVELOPMENT, day)
        }
        remaining -= crop.l2Days

        if (remaining < crop.l3Days) return KcResult(crop.kcMid, CropStage.L3_MID_SEASON, day)
        remaining -= crop.l3Days

        if (remaining < crop.l4Days) {
            val ratio = (remaining + 1.0) / crop.l4Days
            return KcResult(lerp(crop.kcMid, crop.kcEnd, ratio), CropStage.L4_LATE_SEASON, day)
        }

        return KcResult(null, CropStage.POST_SEASON, day)
    }

    private fun lerp(start: Double, end: Double, ratio: Double): Double = start + ratio * (end - start)
}
