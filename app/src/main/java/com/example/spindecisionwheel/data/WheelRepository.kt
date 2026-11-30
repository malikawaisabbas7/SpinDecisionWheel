package com.example.spindecisionwheel.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.spindecisionwheel.model.Entry
import com.example.spindecisionwheel.model.Wheel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

interface WheelRepository {
    val wheels: Flow<List<Wheel>>
    suspend fun save(wheel: Wheel, creating: Boolean)
    suspend fun delete(id: String)
}

class DataStoreWheelRepository(private val store: DataStore<Preferences>) : WheelRepository {
    private val key = stringPreferencesKey("wheels")

    override val wheels = store.data.map { decode(it[key]) }

    override suspend fun save(wheel: Wheel, creating: Boolean) = update { wheels ->
        if (creating) wheels + wheel else {
            check(wheels.any { it.id == wheel.id })
            wheels.map { if (it.id == wheel.id) wheel else it }
        }
    }

    override suspend fun delete(id: String) = update { wheels -> wheels.filterNot { it.id == id } }

    private suspend fun update(transform: (List<Wheel>) -> List<Wheel>) {
        store.edit { preferences -> preferences[key] = encode(transform(decode(preferences[key]))) }
    }

    private fun decode(value: String?): List<Wheel> {
        if (value == null) return emptyList()
        val root = JSONObject(value)
        check(root.getInt("version") == 1)
        val wheels = root.getJSONArray("wheels")
        return List(wheels.length()) { index ->
            val wheel = wheels.getJSONObject(index)
            val entries = wheel.getJSONArray("entries")
            Wheel(wheel.getString("id"), wheel.getString("name"), List(entries.length()) { entryIndex ->
                val entry = entries.getJSONObject(entryIndex)
                Entry(entry.getString("id"), entry.getString("label"))
            })
        }
    }

    private fun encode(wheels: List<Wheel>): String = JSONObject().apply {
        put("version", 1)
        put("wheels", JSONArray(wheels.map { wheel ->
            JSONObject().apply {
                put("id", wheel.id)
                put("name", wheel.name)
                put("entries", JSONArray(wheel.entries.map { entry ->
                    JSONObject().put("id", entry.id).put("label", entry.label)
                }))
            }
        }))
    }.toString()
}
