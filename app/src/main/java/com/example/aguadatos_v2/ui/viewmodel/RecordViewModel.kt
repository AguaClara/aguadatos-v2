package com.example.aguadatos_v2.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aguadatos_v2.data.*
import com.example.aguadatos_v2.AmplifyService
import com.example.aguadatos_v2.AguaDatosAmplify
import com.amplifyframework.datastore.generated.model.RawEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

class RecordViewModel(application: Application) : AndroidViewModel(application) {
    private val amplifyService: AmplifyService = AguaDatosAmplify
    private val _cloudRawWaterRecords = MutableStateFlow<List<RawEntry>>(emptyList())
    val cloudRawWaterRecords: StateFlow<List<RawEntry>> = _cloudRawWaterRecords.asStateFlow()
    private val _isLoadingCloudRecords = MutableStateFlow(false)
    val isLoadingCloudRecords: StateFlow<Boolean> = _isLoadingCloudRecords.asStateFlow()
    private val _cloudRecordsError = MutableStateFlow<String?>(null)
    val cloudRecordsError: StateFlow<String?> = _cloudRecordsError.asStateFlow()
    private val dao = AppDatabase.getDatabase(application).recordDao()

    // TODO: Remove before shipping 
    init {
        viewModelScope.launch {
            if (dao.countCoagulant() == 0) {
                dao.insertAllCoagulant(DummyCoagulantData.records)
            }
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
    val plantFlowRecords = dao.getAllPlantFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val colorRecords = dao.getAllColor()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tankVolumesRecords = dao.getAllTankVolumes()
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
    fun updateCoagulant(record: CoagulantRecord) = viewModelScope.launch {
        dao.updateCoagulant(record)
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

    fun savePlantFlow(plantFlow: String) = viewModelScope.launch {
        dao.insertPlantFlow(
            PlantFlowRecord(plantFlow = plantFlow)
        )
    }

    fun saveColor(color: String) = viewModelScope.launch {
        dao.insertColor(
            ColorRecord(color = color)
        )
    }

    fun saveTankVolumes(
        coagulantTank1: String,
        coagulantTank2: String,
        chlorineTank1: String,
        chlorineTank2: String
    ) = viewModelScope.launch {
        dao.insertTankVolumes(
            TankVolumesRecord(
                coagulantTank1 = coagulantTank1,
                coagulantTank2 = coagulantTank2,
                chlorineTank1 = chlorineTank1,
                chlorineTank2 = chlorineTank2
            )
        )
    }

    fun loadRawEntries() {
        _isLoadingCloudRecords.value = true
        _cloudRecordsError.value = null

        amplifyService.getRawEntries(
            onSuccess = { entries ->
                _cloudRawWaterRecords.value = entries
                _isLoadingCloudRecords.value = false
            },
            onError = { error ->
                _cloudRecordsError.value = error
                _isLoadingCloudRecords.value = false
            }
        )
    }
}
