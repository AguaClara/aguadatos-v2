package com.example.aguadatos_v2.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aguadatos_v2.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine

class RecordViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).recordDao()

    val graphUnits = mapOf(
        "Coag. Dose" to "mL/min",
        "Chlorine Dose" to "mL/min",
        "Raw Water" to "NTU",
        "Filter Turbid." to "NTU",
        "Clarified Turbid." to "NTU"
    )

    // TODO: Remove before shipping 
    init {
        viewModelScope.launch {
            if (dao.countCoagulant() == 0) {
                dao.insertAllCoagulant(DummyCoagulantData.records)
            }
            if (dao.countChlorine() == 0) dao.insertAllChlorine(DummyChlorineData.records)
            if (dao.countRawWater() == 0) dao.insertAllRawWater(DummyRawWaterData.records)
            if (dao.countFilteredWater() == 0) dao.insertAllFilteredWater(DummyFilteredWaterData.records)
            if (dao.countClarifiedWater() == 0) dao.insertAllClarifiedWater(DummyClarifiedWaterData.records)
        }
    }
    val coagulantRecords = dao.getAllCoagulant()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chlorineRecords = dao.getAllChlorine()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rawWaterRecords = dao.getAllRawWater()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredWaterRecords = dao.getAllFilteredWater()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clarifiedWaterRecords = dao.getAllClarifiedWater()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val graphData = combine(
        coagulantRecords, chlorineRecords, rawWaterRecords,
        filteredWaterRecords, clarifiedWaterRecords
    ) { coag, chlor, raw, filtered, clarified ->
        mapOf(
            "Coag. Dose" to coag.sortedBy { it.timestamp }.mapNotNull { r ->
                r.chemFlowRate.toFloatOrNull()?.let { GraphPoint(r.timestamp, it) }
            },
            "Chlorine Dose" to chlor.sortedBy { it.timestamp }.mapNotNull { r ->
                r.chemFlowRate.toFloatOrNull()?.let { GraphPoint(r.timestamp, it) }
            },
            "Raw Water" to raw.sortedBy { it.timestamp }.mapNotNull { r ->
                r.rawWater.toFloatOrNull()?.let { GraphPoint(r.timestamp, it) }
            },
            "Filter Turbid." to filtered.sortedBy { it.timestamp }.mapNotNull { r ->
                r.filteredWater.toFloatOrNull()?.let { GraphPoint(r.timestamp, it) }
            },
            "Clarified Turbid." to clarified.sortedBy { it.timestamp }.mapNotNull { r ->
                r.clarifiedWater.toFloatOrNull()?.let { GraphPoint(r.timestamp, it) }
            },
            // "Plant Flow": decide which record/field feeds this
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    fun saveCoagulant(
        sliderPosition: Float,
        newSliderPos: Float,
        inflowRate: String,
        startVolume: String,
        endVolume: String,
        timeElapsed: String,
        sliderPosOverDose: Float,
        chemicalFlowRate: String
    ) = viewModelScope.launch {
        dao.insertCoagulant(
            CoagulantRecord(
                sliderPos = sliderPosition,
                newSliderPos = newSliderPos,
                waterInflow = inflowRate,
                startVolume = startVolume,
                endVolume = endVolume,
                timeElapsed = timeElapsed,
                sliderPosOverDose = sliderPosOverDose,
                chemFlowRate = chemicalFlowRate
            )
        )
    }

    fun saveChlorine(
        sliderPos: Float,
        newSliderPos: Float,
        waterInflow: String,
        startVolume: String,
        endVolume: String,
        timeElapsed: String,
        sliderPosOverDose: Float,
        chemFlowRate: String
    ) = viewModelScope.launch {
        dao.insertChlorine(
            ChlorineRecord(
                sliderPos = sliderPos,
                newSliderPos = newSliderPos,
                waterInflow = waterInflow,
                startVolume = startVolume,
                endVolume = endVolume,
                timeElapsed = timeElapsed,
                sliderPosOverDose = sliderPosOverDose,
                chemFlowRate = chemFlowRate
            )
        )
    }

    fun saveRawWater(rawWater: String) = viewModelScope.launch {
        dao.insertRawWater(RawWaterRecord(rawWater = rawWater))
    }

    fun saveFilteredWater(filteredWater: String) = viewModelScope.launch {
        dao.insertFilteredWater(FilteredWaterRecord(filteredWater = filteredWater))
    }

    fun saveClarifiedWater(clarifiedWater: String) = viewModelScope.launch {
        dao.insertClarifiedWater(ClarifiedWaterRecord(clarifiedWater = clarifiedWater))
    }
}
