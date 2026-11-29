package com.cwr.irrigation.domain.engine

import com.cwr.irrigation.domain.model.Et0Result
import com.cwr.irrigation.domain.model.WeatherRecord
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import java.time.LocalDate
import java.time.temporal.ChronoField

/** تنفيذ مستقل عن الواجهة لمعادلة FAO-56 اليومية. الوحدات: mm/day و MJ/m²/day و m/s. */
class Et0Engine {
    fun calculate(weather: WeatherRecord): Et0Result {
        val tmax = weather.tmaxC ?: return Et0Result(null, "درجة الحرارة العظمى غير متوفرة")
        val tmin = weather.tminC ?: return Et0Result(null, "درجة الحرارة الصغرى غير متوفرة")
        val solar = weather.solarRadiationMjM2Day ?: return Et0Result(null, "الإشعاع الشمسي غير متوفر")
        val wind2 = windAtTwoMeters(weather) ?: return Et0Result(null, "سرعة الرياح غير متوفرة")

        val tmean = (tmax + tmin) / 2.0
        val esTmax = saturationVaporPressure(tmax)
        val esTmin = saturationVaporPressure(tmin)
        val es = (esTmax + esTmin) / 2.0
        val ea = weather.dewPointC?.let(::saturationVaporPressure)
            ?: weather.relativeHumidityPct?.let { es * (it / 100.0) }
            ?: return Et0Result(null, "نقطة الندى أو الرطوبة النسبية غير متوفرة")
        val delta = 4098.0 * saturationVaporPressure(tmean) / (tmean + 237.3).pow(2)
        val pressure = weather.surfacePressureKpa ?: pressureFromElevation(weather.location.elevationM)
        val gamma = 0.000665 * pressure
        val ra = extraterrestrialRadiation(weather.date, weather.location.latitude)
        val rso = (0.75 + 0.00002 * weather.location.elevationM) * ra
        val rns = (1.0 - 0.23) * max(0.0, solar)
        val ratio = if (rso > 0.0) (solar / rso).coerceIn(0.0, 1.0) else 0.5
        val sigma = 4.903e-9
        val rnl = sigma * (((tmax + 273.16).pow(4) + (tmin + 273.16).pow(4)) / 2.0) *
            (0.34 - 0.14 * sqrt(max(ea, 0.0))) * (1.35 * ratio - 0.35)
        val rn = rns - rnl
        val numerator = 0.408 * delta * rn + gamma * (900.0 / (tmean + 273.0)) * wind2 * max(es - ea, 0.0)
        val denominator = delta + gamma * (1.0 + 0.34 * wind2)
        val et0 = if (denominator > 0.0) max(0.0, numerator / denominator) else null
        return Et0Result(et0, if (et0 == null) "تعذر إكمال مقام المعادلة" else null, wind2, rn)
    }

    private fun saturationVaporPressure(temperatureC: Double): Double =
        0.6108 * exp((17.27 * temperatureC) / (temperatureC + 237.3))

    private fun pressureFromElevation(elevationM: Double): Double =
        101.3 * ((293.0 - 0.0065 * elevationM) / 293.0).pow(5.26)

    private fun windAtTwoMeters(weather: WeatherRecord): Double? = weather.windSpeed2mMs
        ?: weather.windSpeed10mMs?.let { it * 4.87 / ln(67.8 * 10.0 - 5.42) }

    private fun extraterrestrialRadiation(date: LocalDate, latitudeDeg: Double): Double {
        val gsc = 0.0820
        val phi = Math.toRadians(latitudeDeg)
        val j = date.get(ChronoField.DAY_OF_YEAR)
        val dr = 1.0 + 0.033 * cos(2.0 * Math.PI * j / 365.0)
        val solarDeclination = 0.409 * sin(2.0 * Math.PI * j / 365.0 - 1.39)
        val sunsetAngle = acos((-kotlin.math.tan(phi) * kotlin.math.tan(solarDeclination)).coerceIn(-1.0, 1.0))
        return (24.0 * 60.0 / Math.PI) * gsc * dr * (
            sunsetAngle * sin(phi) * sin(solarDeclination) +
                cos(phi) * cos(solarDeclination) * sin(sunsetAngle)
            )
    }
}
