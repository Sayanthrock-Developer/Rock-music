package com.rockmusic.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.rockmusic.app.domain.model.LocalTrack
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class Playlist(
    val id: String,
    val name: String,
    val trackUris: List<String>
)

@Singleton
class PlaylistStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("rock_playlists", Context.MODE_PRIVATE)
    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    init {
        loadPlaylists()
    }

    private fun loadPlaylists() {
        val jsonString = prefs.getString("playlists_data", null)
        if (jsonString.isNullOrBlank()) {
            _playlists.value = emptyList()
            return
        }
        runCatching {
            val list = mutableListOf<Playlist>()
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", obj.getString("name"))
                val name = obj.getString("name")
                val tracksArray = obj.getJSONArray("trackUris")
                val trackUris = mutableListOf<String>()
                for (j in 0 until tracksArray.length()) {
                    trackUris.add(tracksArray.getString(j))
                }
                list.add(Playlist(id, name, trackUris))
            }
            _playlists.value = list
        }.onFailure {
            _playlists.value = emptyList()
        }
    }

    private fun savePlaylists() {
        runCatching {
            val array = JSONArray()
            _playlists.value.forEach { playlist ->
                val obj = JSONObject().apply {
                    put("id", playlist.id)
                    put("name", playlist.name)
                    val tracksArray = JSONArray()
                    playlist.trackUris.forEach { tracksArray.put(it) }
                    put("trackUris", tracksArray)
                }
                array.put(obj)
            }
            prefs.edit().putString("playlists_data", array.toString()).apply()
        }
    }

    fun createPlaylist(name: String) {
        val cleanedName = name.trim()
        if (cleanedName.isEmpty()) return
        val current = _playlists.value.toMutableList()
        val id = System.currentTimeMillis().toString()
        if (current.none { it.name.equals(cleanedName, ignoreCase = true) }) {
            current.add(Playlist(id, cleanedName, emptyList()))
            _playlists.value = current
            savePlaylists()
        }
    }

    fun deletePlaylist(id: String) {
        val current = _playlists.value.toMutableList()
        current.removeAll { it.id == id }
        _playlists.value = current
        savePlaylists()
    }

    fun addTrackToPlaylist(playlistId: String, trackUri: String) {
        val current = _playlists.value.toMutableList()
        val index = current.indexOfFirst { it.id == playlistId }
        if (index != -1) {
            val pl = current[index]
            if (!pl.trackUris.contains(trackUri)) {
                current[index] = pl.copy(trackUris = pl.trackUris + trackUri)
                _playlists.value = current
                savePlaylists()
            }
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackUri: String) {
        val current = _playlists.value.toMutableList()
        val index = current.indexOfFirst { it.id == playlistId }
        if (index != -1) {
            val pl = current[index]
            current[index] = pl.copy(trackUris = pl.trackUris - trackUri)
            _playlists.value = current
            savePlaylists()
        }
    }
}
