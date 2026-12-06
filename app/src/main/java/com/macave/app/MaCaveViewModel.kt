package com.macave.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.macave.app.data.Bottle
import com.macave.app.data.BottleDao
import com.macave.app.data.TypeCount
import com.macave.app.importer.ImportResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MaCaveViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: BottleDao = (application as MaCaveApp).database.bottleDao()

    val bottles: StateFlow<List<Bottle>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalBottles: StateFlow<Int?> = dao.observeTotalBottles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val countsByType: StateFlow<List<TypeCount>> = dao.observeCountsByType()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val countsByRegion: StateFlow<List<TypeCount>> = dao.observeCountsByRegion()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val countsByCepage: StateFlow<List<TypeCount>> = dao.observeCountsByCepage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val countsByCellar: StateFlow<List<TypeCount>> = dao.observeCountsByCellar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun bottle(id: Long): Flow<Bottle?> = dao.observeById(id)

    fun save(bottle: Bottle) {
        viewModelScope.launch {
            if (bottle.id == 0L) dao.insert(bottle) else dao.update(bottle)
        }
    }

    fun delete(bottle: Bottle) {
        viewModelScope.launch { dao.delete(bottle) }
    }

    fun adjustQuantity(bottle: Bottle, delta: Int) {
        val newQuantity = (bottle.quantity + delta).coerceAtLeast(0)
        if (newQuantity != bottle.quantity) {
            viewModelScope.launch { dao.update(bottle.copy(quantity = newQuantity)) }
        }
    }

    fun importBottles(newBottles: List<Bottle>, onDone: (Int) -> Unit) {
        viewModelScope.launch {
            dao.insertAll(newBottles)
            onDone(newBottles.size)
        }
    }

    private val _importPreview = MutableStateFlow<ImportResult?>(null)
    val importPreview: StateFlow<ImportResult?> = _importPreview

    fun setImportPreview(result: ImportResult?) {
        _importPreview.value = result
    }
}
