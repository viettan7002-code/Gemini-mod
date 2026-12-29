package com.example

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppUiState(
    val selectedTheme: AppVisualTheme = AppVisualTheme.CEMENT_ORANGE,
    val chatOpacity: Float = 0.80f,
    val prompts: List<PromptTemplate> = emptyList(),
    val orbXFraction: Float = 0.94f,
    val orbYFraction: Float = 0.68f,
    val selectedAlias: AppAliasOption = AppAliasOption.CEMENT_ORANGE,
    val isMenuOpen: Boolean = false,
    val isLoading: Boolean = true,
    val loadingProgress: Int = 0,
    val currentUrl: String = GEMINI_APP_URL,
    val statusMessage: String? = null,
    val pendingScreenshotUri: Uri? = null
) {
    companion object {
        const val GEMINI_APP_URL = "https://gemini.google.com/app"
    }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val promptManager = PromptManager(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): AppUiState {
        val (orbX, orbY) = promptManager.getOrbPosition()
        return AppUiState(
            selectedTheme = promptManager.getSelectedTheme(),
            chatOpacity = promptManager.getChatOpacity(),
            prompts = promptManager.getPrompts(),
            orbXFraction = orbX,
            orbYFraction = orbY,
            selectedAlias = detectActiveAlias()
        )
    }

    private fun detectActiveAlias(): AppAliasOption {
        val context = getApplication<Application>()
        val pm = context.packageManager
        for (option in AppAliasOption.entries) {
            val component = ComponentName(context.packageName, option.componentClassName)
            val state = pm.getComponentEnabledSetting(component)
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return option
            }
        }
        return promptManager.getSelectedAlias()
    }

    fun setMenuOpen(open: Boolean) {
        _uiState.update { it.copy(isMenuOpen = open) }
    }

    fun selectTheme(theme: AppVisualTheme) {
        promptManager.setSelectedTheme(theme)
        _uiState.update { it.copy(selectedTheme = theme) }
    }

    fun updateChatOpacity(opacity: Float) {
        val clamped = opacity.coerceIn(PromptManager.MIN_OPACITY, PromptManager.MAX_OPACITY)
        promptManager.setChatOpacity(clamped)
        _uiState.update { it.copy(chatOpacity = clamped) }
    }

    fun addCustomPrompt(title: String, content: String) {
        val updated = promptManager.addCustomPrompt(title, content)
        _uiState.update { it.copy(prompts = updated) }
    }

    fun deleteCustomPrompt(id: String) {
        val updated = promptManager.deleteCustomPrompt(id)
        _uiState.update { it.copy(prompts = updated) }
    }

    fun updateOrbPosition(xFraction: Float, yFraction: Float) {
        val clampedX = xFraction.coerceIn(0f, 1f)
        val clampedY = yFraction.coerceIn(0f, 1f)
        promptManager.saveOrbPosition(clampedX, clampedY)
        _uiState.update {
            it.copy(
                orbXFraction = clampedX,
                orbYFraction = clampedY
            )
        }
    }

    fun updateLoadingState(isLoading: Boolean, progress: Int, url: String? = null) {
        _uiState.update { state ->
            state.copy(
                isLoading = isLoading,
                loadingProgress = progress,
                currentUrl = url ?: state.currentUrl
            )
        }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun setPendingScreenshotUri(uri: Uri?) {
        _uiState.update { it.copy(pendingScreenshotUri = uri) }
    }

    fun switchAppAlias(target: AppAliasOption): Boolean {
        val context = getApplication<Application>()
        val pm = context.packageManager
        return try {
            val targetComponent = ComponentName(context.packageName, target.componentClassName)
            pm.setComponentEnabledSetting(
                targetComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            AppAliasOption.entries
                .filter { it != target }
                .forEach { other ->
                    val otherComponent = ComponentName(context.packageName, other.componentClassName)
                    pm.setComponentEnabledSetting(
                        otherComponent,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            promptManager.setSelectedAlias(target)
            _uiState.update { it.copy(selectedAlias = target) }
            true
        } catch (_: Exception) {
            false
        }
    }
}
