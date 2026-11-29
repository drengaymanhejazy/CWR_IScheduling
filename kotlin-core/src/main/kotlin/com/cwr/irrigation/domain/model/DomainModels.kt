package com.cwr.irrigation.domain.model

import java.time.LocalDate

data class GeoLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val elevationM: Double
)

enum class WeatherStatus { ACTUAL, ALTERNATIVE, FORECAST, INCOMPLETE }

data class WeatherRecord(
    val date: LocalDate,
    val location: GeoLocation,
    val tminC: Double?,
    val tmaxC: Double?,
    val dewPointC: Double? = null,
    val relativeHumidityPct: Double? = null,
    val solarRadiationMjM2Day: Double? = null,
    val windSpeed10mMs: Double? = null,
    val windSpeed2mMs: Double? = null,
    val surfacePressureKpa: Double? = null,
    val precipitationMm: Double = 0.0,
    val status: WeatherStatus = WeatherStatus.INCOMPLETE,
    val source: String? = null
)

data class Crop(
    val id: String,
    val nameAr: String,
    val kcIni: Double,
    val kcMid: Double,
    val kcEnd: Double,
    val l1Days: Int,
    val l2Days: Int,
    val l3Days: Int,
    val l4Days: Int,
    val rootDepthMinCm: Int? = null,
    val rootDepthMaxCm: Int? = null,
    val plantingWindow: String? = null
) {
    val seasonLengthDays: Int get() = l1Days + l2Days + l3Days + l4Days
}

enum class CropStage { BEFORE_SEASON, L1_INITIAL, L2_DEVELOPMENT, L3_MID_SEASON, L4_LATE_SEASON, POST_SEASON }

data class KcResult(
    val kc: Double?,
    val stage: CropStage,
    val dayFromStart: Long
)

data class Et0Result(
    val et0MmDay: Double?,
    val reason: String? = null,
    val windSpeed2mMs: Double? = null,
    val netRadiationMjM2Day: Double? = null
)

data class SoilAnalysis(
    val texture: String? = null,
    val rootDepthCm: Double? = null,
    val fieldCapacityPct: Double? = null,
    val wiltingPointPct: Double? = null,
    val mad: Double? = null,
    val ph: Double? = null,
    val ecDsM: Double? = null,
    val organicMatterPct: Double? = null,
    val nitrogenMgKg: Double? = null,
    val phosphorusMgKg: Double? = null,
    val potassiumMgKg: Double? = null
)

enum class IrrigationMethod { SURFACE, SPRINKLER, DRIP_GR, EXTERNAL_EMITTERS, RAINFED, OTHER }

data class IrrigationProfile(
    val method: IrrigationMethod? = null,
    val coverageCoefficient: Double = 1.0,
    val efficiency: Double? = null,
    val initialDeficitMm: Double? = null,
    val carryoverStorageMm: Double? = null
)

data class FieldProfile(
    val fieldId: String,
    val name: String,
    val area: Double,
    val areaUnit: String = "dunum",
    val crop: Crop,
    val seasonStart: LocalDate,
    val soil: SoilAnalysis,
    val irrigation: IrrigationProfile
)

data class DailyWaterInput(
    val date: LocalDate,
    val etcMm: Double?,
    val rainMm: Double = 0.0,
    val actualIrrigationMm: Double = 0.0
)

data class SoilWaterDay(
    val input: DailyWaterInput,
    val soilWaterMm: Double,
    val effectiveRainMm: Double,
    val irrigationEffectiveMm: Double,
    val depletionMm: Double,
    val moisturePct: Double,
    val madReached: Boolean
)

data class SoilWaterSimulation(
    val tawMm: Double?,
    val rawMm: Double?,
    val initialStorageMm: Double?,
    val finalStorageMm: Double?,
    val rows: List<SoilWaterDay>,
    val reason: String? = null
)
