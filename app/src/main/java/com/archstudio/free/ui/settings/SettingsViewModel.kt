package com.archstudio.free.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archstudio.free.BuildConfig
import com.archstudio.free.data.local.ThemePreferences
import com.archstudio.free.domain.model.ProjectBlueprint
import com.archstudio.free.domain.model.ThemeMode
import com.archstudio.free.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themePreferences: ThemePreferences,
    private val projectRepository: ProjectRepository,
    private val json: Json
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = themePreferences.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ThemeMode.AMOLED_DARK
    )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { themePreferences.setThemeMode(mode) }
    }

    fun importBlueprintFromJson(rawJson: String) {
        viewModelScope.launch {
            val parsed = runCatching { json.decodeFromString<ProjectBlueprint>(rawJson) }.getOrNull()
            if (parsed == null) {
                _statusMessage.value = "Invalid JSON blueprint format"
            } else {
                val now = System.currentTimeMillis()
                projectRepository.insertProject(parsed.copy(id = 0L, createdAt = now, updatedAt = now))
                _statusMessage.value = "Imported \"${parsed.title}\" successfully"
            }
        }
    }

    fun checkGitHubUpdates() {
        viewModelScope.launch {
            _statusMessage.value = "Checking GitHub Releases..."
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = URL("https://api.github.com/repos/flexblesoftware/ArchStudio/releases/latest")
                        .openConnection() as HttpURLConnection
                    conn.connectTimeout = 6000
                    conn.readTimeout = 6000
                    conn.setRequestProperty("Accept", "application/vnd.github+json")
                    if (conn.responseCode == 200) {
                        val body = conn.inputStream.bufferedReader().use { it.readText() }
                        val tag = json.parseToJsonElement(body).jsonObject["tag_name"]?.jsonPrimitive?.content
                        if (tag != null && tag.removePrefix("v") != BuildConfig.VERSION_NAME) {
                            "Update available: $tag (current v${BuildConfig.VERSION_NAME})"
                        } else {
                            "You are on the latest version (v${BuildConfig.VERSION_NAME})"
                        }
                    } else if (conn.responseCode == 404) {
                        "No GitHub Release published yet (v${BuildConfig.VERSION_NAME})"
                    } else {
                        "Unable to check updates (HTTP ${conn.responseCode})"
                    }
                }.getOrElse { "Offline — connect to internet to check GitHub Releases" }
            }
            _statusMessage.value = result
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }
}
