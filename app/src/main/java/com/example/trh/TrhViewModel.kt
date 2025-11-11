package com.example.trh

import android.app.Application
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.exp
import android.content.Context

// DataStore delegate on Context (same file is fine)
private val Context.dataStore by preferencesDataStore(name = "trh_prefs")

class TrhViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Preferences keys
    private val KEY_T_IN   = floatPreferencesKey("t_in")
    private val KEY_T_OUT  = floatPreferencesKey("t_out")
    private val KEY_RH_IN  = floatPreferencesKey("rh_in")
    private val KEY_RH_OUT = floatPreferencesKey("rh_out")

    private val ctx = getApplication<Application>()

    // UI state defaults
    private val _tIn   = MutableStateFlow(20.0f)
    private val _tOut  = MutableStateFlow(10.0f)
    private val _rhIn  = MutableStateFlow(50.0f)
    private val _rhOut = MutableStateFlow(60.0f)

    val tIn = _tIn
    val tOut = _tOut
    val rhIn = _rhIn
    val rhOut = _rhOut

    init {
        // Load once from DataStore
        viewModelScope.launch {
            ctx.dataStore.data.collect { prefs ->
                _tIn.value   = prefs[KEY_T_IN]   ?: 20.0f
                _tOut.value  = prefs[KEY_T_OUT]  ?: 10.0f
                _rhIn.value  = prefs[KEY_RH_IN]  ?: 50.0f
                _rhOut.value = prefs[KEY_RH_OUT] ?: 60.0f
            }
        }
    }

    fun setTIn(v: Float)   = update(KEY_T_IN,   _tIn, v)
    fun setTOut(v: Float)  = update(KEY_T_OUT,  _tOut, v)
    fun setRhIn(v: Float)  = update(KEY_RH_IN,  _rhIn, v)
    fun setRhOut(v: Float) = update(KEY_RH_OUT, _rhOut, v)

    private fun update(
        key: androidx.datastore.preferences.core.Preferences.Key<Float>,
        state: MutableStateFlow<Float>,
        v: Float
    ) {
        state.value = v
        viewModelScope.launch {
            ctx.dataStore.edit { it[key] = v }
        }
    }

    // Vapor density (absolute humidity) in g/m^3
    fun vaporDensity(tC: Double, rhPct: Double): Double {
        val es = 6.112 * exp((17.62 * tC) / (243.12 + tC)) // hPa
        val e = (rhPct / 100.0) * es                       // hPa
        return 216.7 * e / (tC + 273.15)
    }
}
