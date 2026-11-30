package com.example.spindecisionwheel.ui.wheel

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spindecisionwheel.data.WheelRepository
import com.example.spindecisionwheel.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class Spin(val winnerId: String, val target: Float, val startedAtMillis: Long)

data class WheelState(
    val wheel: Wheel? = null,
    val loading: Boolean = true,
    val angle: Float = 0f,
    val spin: Spin? = null,
    val winnerId: String? = null,
    val busy: Boolean = false,
    val failed: Boolean = false,
) {
    val winner get() = wheel?.entries?.find { it.id == winnerId }
    val canSpin get() = (wheel?.entries?.size ?: 0) >= 2 && spin == null && !busy
}

class WheelViewModel(
    private val repository: WheelRepository,
    private val saved: SavedStateHandle,
) : ViewModel() {
    private val id: String = checkNotNull(saved["wheelId"])
    private val preset = presets.find { it.id == id }
    val isCustom = preset == null
    private val mutable = MutableStateFlow(WheelState(
        wheel = preset?.let { wheel ->
            val removed = saved.get<ArrayList<String>>("removed").orEmpty()
            wheel.copy(entries = wheel.entries.filterNot { it.id in removed })
        },
        loading = isCustom,
        angle = saved.get<Float>("angle") ?: 0f,
        winnerId = saved["winnerId"],
    ))
    val state = mutable.asStateFlow()

    init {
        if (isCustom) viewModelScope.launch {
            repository.wheels.catch {
                mutable.value = mutable.value.copy(loading = false, failed = true)
            }.collect { wheels ->
                val wheel = wheels.find { it.id == id }
                val current = mutable.value
                mutable.value = if (current.wheel != null && current.wheel.entries != wheel?.entries &&
                    current.spin == null && !current.busy
                ) {
                    resetResult()
                    current.copy(wheel = wheel, loading = false, angle = 0f, winnerId = null)
                } else current.copy(wheel = wheel, loading = false)
            }
        }
    }

    fun spin() {
        val current = mutable.value
        if (!current.canSpin) return
        val entries = checkNotNull(current.wheel).entries
        val index = pickIndex(entries.size)
        val spin = Spin(entries[index].id, stopAngle(current.angle, index, entries.size),
            SystemClock.elapsedRealtime())
        saved["angle"] = spin.target % 360f
        saved["winnerId"] = spin.winnerId
        mutable.value = current.copy(spin = spin, winnerId = null, failed = false)
    }

    fun finish(spin: Spin) {
        val current = mutable.value
        if (current.spin != spin) return
        mutable.value = current.copy(spin = null, winnerId = spin.winnerId, angle = spin.target % 360f)
    }

    private fun resetResult() {
        saved["angle"] = 0f
        saved.remove<String>("winnerId")
    }
}
