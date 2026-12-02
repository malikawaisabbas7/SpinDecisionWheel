package com.example.spindecisionwheel.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spindecisionwheel.data.WheelRepository
import com.example.spindecisionwheel.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal const val MAX_OPTIONS = 12

data class EditorState(
    val name: String = "",
    val options: List<Entry> = emptyList(),
    val loading: Boolean = true,
    val saving: Boolean = false,
    val ready: Boolean = false,
    val validated: Boolean = false,
    val failed: Boolean = false,
    val savedWheel: SavedWheel? = null,
)

data class SavedWheel(val id: String, val open: Boolean)

class WheelEditorViewModel(
    private val repository: WheelRepository,
    private val saved: SavedStateHandle,
) : ViewModel() {
    private val id: String? = saved["wheelId"]
    val editing = id != null
    private val mutable = MutableStateFlow(EditorState())
    val state = mutable.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val original = id?.let { key -> checkNotNull(repository.wheels.first().find { it.id == key }) }
                val initialOptions = original?.entries.orEmpty().let { entries ->
                    entries + List((if (editing) 2 - entries.size else 4).coerceAtLeast(0)) {
                        Entry(newId(), "")
                    }
                }
                val draftIds = saved.get<ArrayList<String>>("draftIds")
                val draftLabels = saved.get<ArrayList<String>>("draftLabels")
                mutable.value = EditorState(
                    name = saved["draftName"] ?: original?.name.orEmpty(),
                    options = if (draftIds != null && draftLabels != null) {
                        draftIds.zip(draftLabels, ::Entry)
                    } else saved.get<String>("draftOptions")?.let { previous ->
                        val labels = parseOptions(previous)
                        labels.map { Entry(newId(), it) } + List((2 - labels.size).coerceAtLeast(0)) {
                            Entry(newId(), "")
                        }
                    } ?: initialOptions,
                    loading = false,
                    ready = true,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutable.value = EditorState(loading = false, failed = true)
            }
        }
    }

    fun name(value: String) {
        saved["draftName"] = value
        mutable.value = mutable.value.copy(name = value)
    }

    fun option(id: String, text: String) {
        updateOptions(mutable.value.options.map { if (it.id == id) it.copy(label = text) else it })
    }

    fun addOption() {
        val options = mutable.value.options
        if (options.size < MAX_OPTIONS) updateOptions(options + Entry(newId(), ""))
    }

    fun removeOption(id: String) {
        val options = mutable.value.options
        if (options.size > 2) updateOptions(options.filterNot { it.id == id })
    }

    private fun updateOptions(options: List<Entry>) {
        saved["draftIds"] = ArrayList(options.map(Entry::id))
        saved["draftLabels"] = ArrayList(options.map(Entry::label))
        mutable.value = mutable.value.copy(options = options)
    }

    fun save(open: Boolean) {
        val draft = mutable.value
        if (!draft.ready || draft.saving || draft.savedWheel != null) return
        val entries = draft.options.map { it.copy(label = it.label.trim()) }.filter { it.label.isNotEmpty() }
        if (draft.name.isBlank() || entries.size < 2 || draft.options.size > MAX_OPTIONS) {
            mutable.value = draft.copy(validated = true)
            return
        }
        mutable.value = draft.copy(saving = true, failed = false)
        val wheel = Wheel(id ?: newId(), draft.name.trim(), entries)
        viewModelScope.launch {
            try {
                repository.save(wheel, creating = !editing)
                mutable.value = mutable.value.copy(saving = false, savedWheel = SavedWheel(wheel.id, open && !editing))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutable.value = mutable.value.copy(saving = false, failed = true)
            }
        }
    }
}
