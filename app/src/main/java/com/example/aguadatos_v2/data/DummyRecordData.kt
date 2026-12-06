package com.example.aguadatos_v2.data

import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

private const val HOUR = 60 * 60 * 1000L
private const val COUNT = 56          // number of readings per table
private const val INTERVAL_HOURS = 3  // hours between readings

private val rng = Random(42)          // fixed seed = same data every run

// Always Locale.US: a comma decimal (e.g. "0,42") would make toFloatOrNull() return null.
private fun fmt(value: Double, decimals: Int) =
    String.format(Locale.US, "%.${decimals}f", value)

// Oldest first, newest reading is "now".
private fun timestampsFromNow(): List<Long> {
    val now = System.currentTimeMillis()
    return List(COUNT) { i -> now - (COUNT - 1 - i) * INTERVAL_HOURS * HOUR }
}

// Raw turbidity (NTU): baseline + daily cycle + one storm spike + noise.
// Everything else is derived from this so the graphs correlate.
private val rawSeries: List<Double> by lazy {
    List(COUNT) { i ->
        val daily = 6 * sin(i * 2 * PI / 8)
        val spike = 35 * exp(-((i - 38.0) / 4.0).pow(2))
        max(2.0, 20 + daily + spike + rng.nextDouble(-2.0, 2.0))
    }
}

private val clarifiedSeries: List<Double> by lazy {
    rawSeries.map { max(0.8, it * 0.15 + rng.nextDouble(-0.4, 0.4)) }
}

private val filteredSeries: List<Double> by lazy {
    clarifiedSeries.map { max(0.05, it * 0.06 + rng.nextDouble(-0.03, 0.03)) }
}

// Shared shape for coagulant and chlorine rows.
private data class ChemRow(
    val timestamp: Long,
    val sliderPos: Float,
    val newSliderPos: Float,
    val waterInflow: String,
    val startVolume: String,
    val endVolume: String,
    val timeElapsed: String,
    val sliderPosOverDose: Float,
    val chemFlowRate: String
)

private fun buildChemRows(
    startSlider: Float,
    flowBase: Double,          // flow rate at zero turbidity
    flowPerNtu: Double,        // how much dose rises per NTU of raw water
    tankVolume: Double
): List<ChemRow> {
    val t = timestampsFromNow()
    var slider = startSlider
    return List(COUNT) { i ->
        val newSlider = (slider + rng.nextDouble(-2.5, 3.0).toFloat()).coerceIn(5f, 90f)
        val elapsed = rng.nextInt(270, 380)
        val inflow = 120 + rawSeries[i] * 0.4 + rng.nextDouble(-8.0, 8.0)
        val start = tankVolume + rng.nextDouble(-30.0, 30.0)
        val end = start - rng.nextDouble(25.0, 60.0)
        val flow = flowBase + rawSeries[i] * flowPerNtu + rng.nextDouble(-0.03, 0.03)

        ChemRow(
            timestamp = t[i],
            sliderPos = slider,
            newSliderPos = newSlider,
            waterInflow = fmt(inflow, 1),
            startVolume = fmt(start, 1),
            endVolume = fmt(end, 1),
            timeElapsed = elapsed.toString(),
            sliderPosOverDose = newSlider - slider,
            chemFlowRate = fmt(flow, 2)
        ).also { slider = newSlider }   // next row starts where this one ended
    }
}

object DummyCoagulantData {
    val records: List<CoagulantRecord> by lazy {
        buildChemRows(startSlider = 35f, flowBase = 0.5, flowPerNtu = 0.02, tankVolume = 1000.0)
            .map {
                CoagulantRecord(
                    timestamp = it.timestamp,
                    sliderPos = it.sliderPos,
                    newSliderPos = it.newSliderPos,
                    waterInflow = it.waterInflow,
                    startVolume = it.startVolume,
                    endVolume = it.endVolume,
                    timeElapsed = it.timeElapsed,
                    sliderPosOverDose = it.sliderPosOverDose,
                    chemFlowRate = it.chemFlowRate
                )
            }
    }
}

object DummyChlorineData {
    val records: List<ChlorineRecord> by lazy {
        buildChemRows(startSlider = 20f, flowBase = 0.3, flowPerNtu = 0.008, tankVolume = 500.0)
            .map {
                ChlorineRecord(
                    timestamp = it.timestamp,
                    sliderPos = it.sliderPos,
                    newSliderPos = it.newSliderPos,
                    waterInflow = it.waterInflow,
                    startVolume = it.startVolume,
                    endVolume = it.endVolume,
                    timeElapsed = it.timeElapsed,
                    sliderPosOverDose = it.sliderPosOverDose,
                    chemFlowRate = it.chemFlowRate
                )
            }
    }
}

object DummyRawWaterData {
    val records: List<RawWaterRecord> by lazy {
        val t = timestampsFromNow()
        rawSeries.mapIndexed { i, v -> RawWaterRecord(timestamp = t[i], rawWater = fmt(v, 1)) }
    }
}

object DummyClarifiedWaterData {
    val records: List<ClarifiedWaterRecord> by lazy {
        val t = timestampsFromNow()
        clarifiedSeries.mapIndexed { i, v ->
            ClarifiedWaterRecord(timestamp = t[i], clarifiedWater = fmt(v, 1))
        }
    }
}

object DummyFilteredWaterData {
    val records: List<FilteredWaterRecord> by lazy {
        val t = timestampsFromNow()
        filteredSeries.mapIndexed { i, v ->
            FilteredWaterRecord(timestamp = t[i], filteredWater = fmt(v, 2))
        }
    }
}