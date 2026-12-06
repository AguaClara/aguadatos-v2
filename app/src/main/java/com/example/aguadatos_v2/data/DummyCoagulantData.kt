package com.example.aguadatos_v2.data

object DummyCoagulantData {

    private const val HOUR = 60 * 60 * 1000L
    private val now = System.currentTimeMillis()

    val records = listOf(
        CoagulantRecord(
            timestamp = now - 72 * HOUR,
            sliderPos = 35.0f,
            newSliderPos = 38.5f,
            waterInflow = "120.5",
            startVolume = "1000.0",
            endVolume = "940.0",
            timeElapsed = "300",
            sliderPosOverDose = 3.5f,
            chemFlowRate = "0.85"
        ),
        CoagulantRecord(
            timestamp = now - 60 * HOUR,
            sliderPos = 38.5f,
            newSliderPos = 36.0f,
            waterInflow = "135.2",
            startVolume = "950.0",
            endVolume = "890.0",
            timeElapsed = "280",
            sliderPosOverDose = -2.5f,
            chemFlowRate = "0.92"
        ),
        CoagulantRecord(
            timestamp = now - 48 * HOUR,
            sliderPos = 36.0f,
            newSliderPos = 40.0f,
            waterInflow = "142.8",
            startVolume = "980.0",
            endVolume = "905.0",
            timeElapsed = "320",
            sliderPosOverDose = 4.0f,
            chemFlowRate = "1.05"
        ),
        CoagulantRecord(
            timestamp = now - 36 * HOUR,
            sliderPos = 40.0f,
            newSliderPos = 42.5f,
            waterInflow = "150.0",
            startVolume = "1020.0",
            endVolume = "930.0",
            timeElapsed = "350",
            sliderPosOverDose = 2.5f,
            chemFlowRate = "1.12"
        ),
        CoagulantRecord(
            timestamp = now - 24 * HOUR,
            sliderPos = 42.5f,
            newSliderPos = 41.0f,
            waterInflow = "138.6",
            startVolume = "990.0",
            endVolume = "925.0",
            timeElapsed = "295",
            sliderPosOverDose = -1.5f,
            chemFlowRate = "0.98"
        ),
        CoagulantRecord(
            timestamp = now - 12 * HOUR,
            sliderPos = 41.0f,
            newSliderPos = 44.0f,
            waterInflow = "160.3",
            startVolume = "1050.0",
            endVolume = "955.0",
            timeElapsed = "360",
            sliderPosOverDose = 3.0f,
            chemFlowRate = "1.20"
        ),
        CoagulantRecord(
            timestamp = now - 6 * HOUR,
            sliderPos = 44.0f,
            newSliderPos = 43.0f,
            waterInflow = "155.7",
            startVolume = "1000.0",
            endVolume = "920.0",
            timeElapsed = "330",
            sliderPosOverDose = -1.0f,
            chemFlowRate = "1.15"
        ),
        CoagulantRecord(
            timestamp = now - 1 * HOUR,
            sliderPos = 43.0f,
            newSliderPos = 45.5f,
            waterInflow = "148.9",
            startVolume = "975.0",
            endVolume = "890.0",
            timeElapsed = "310",
            sliderPosOverDose = 2.5f,
            chemFlowRate = "1.08"
        )
    )
}