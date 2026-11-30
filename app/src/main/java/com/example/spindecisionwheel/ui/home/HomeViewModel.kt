package com.example.spindecisionwheel.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spindecisionwheel.data.WheelRepository
import com.example.spindecisionwheel.model.Wheel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: WheelRepository) : ViewModel() {
    val failure = MutableStateFlow(false)
    val wheels = repository.wheels.catch { failure.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList<Wheel>())

    fun delete(id: String) {
        viewModelScope.launch {
            try {
                repository.delete(id)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                failure.value = true
            }
        }
    }
}
