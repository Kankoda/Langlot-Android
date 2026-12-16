package com.kankoda.langlot.demo

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kankoda.langlot.Langlot
import com.kankoda.langlot.LanglotCandidate
import com.kankoda.langlot.LanglotLanguage
import com.kankoda.langlot.licenses.LanglotLicenseType
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * This context wraps a Langlot instance, and keeps track of the typed text, the current candidates and loading state.
 *
 * It's a view model, so that it survives configuration changes like rotations.
 */
class DemoContext(application: Application) : AndroidViewModel(application) {

    /** The internal Kankoda license key, which unlocks all `com.kankoda.*` application IDs without network access. */
    private val licenseKey = "8AD22D55-827E-47A6-943E-AA7C9D76EBD3"

    /** The Langlot instance, which needs a license for every language. */
    private val langlot = Langlot(application)

    private val preferences = application.getSharedPreferences("com.kankoda.langlot.demo", Context.MODE_PRIVATE)

    /** Whether the license has been registered. */
    private var isLicenseRegistered = false

    /** The job that sets the selected language, which is cancelled when another language is selected. */
    private var languageJob: Job? = null

    /** The text that the user has typed, with the cursor position. */
    var text by mutableStateOf(TextFieldValue(""))
        private set

    /** The candidates for the current text. */
    var candidates by mutableStateOf(emptyList<LanglotCandidate>())
        private set

    /** The selected language, which may still be loading. */
    var selectedLanguage by mutableStateOf(storedLanguage())
        private set

    /** The currently loaded language. */
    var loadedLanguage by mutableStateOf<LanglotLanguage?>(null)
        private set

    /** The download progress of the selected language, if it's downloading. */
    var downloadProgress by mutableStateOf<Double?>(null)
        private set

    /** The most recent error, if any. */
    var error by mutableStateOf<Throwable?>(null)
        private set

    /** Languages that are downloaded, which is refreshed after each change. */
    var downloadedLanguages by mutableStateOf(emptySet<LanglotLanguage>())
        private set

    init {
        setLanguage(selectedLanguage)
    }

    /** Whether the selected language is loading. */
    val isLoading: Boolean
        get() = selectedLanguage != loadedLanguage && error == null

    /** Update the text that the user has typed. */
    fun updateText(value: TextFieldValue) {
        val isChanged = value.text != text.text
        text = value
        if (isChanged) updateCandidates()
    }

    /** Clear the text. */
    fun clearText() = updateText(TextFieldValue(""))

    /** Set the language, and download it if needed. */
    fun setLanguage(language: LanglotLanguage) {
        selectedLanguage = language
        preferences.edit().putString(LANGUAGE_KEY, language.id).apply()
        error = null
        downloadProgress = if (langlot.hasDownloaded(language)) null else 0.0
        languageJob?.cancel()
        languageJob = viewModelScope.launch {
            try {
                registerLicense()
                langlot.setLanguage(language) { progress ->
                    // Progress is reported on a background thread
                    viewModelScope.launch(Dispatchers.Main) {
                        if (selectedLanguage == language && loadedLanguage != language) downloadProgress = progress
                    }
                }
                loadedLanguage = langlot.language
                downloadProgress = null
                updateCandidates()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e
                downloadProgress = null
            }
            refreshDownloads()
        }
    }

    /** Remove the downloaded file for a language. */
    fun removeDownload(language: LanglotLanguage) {
        try {
            langlot.removeDownload(language)
            if (loadedLanguage == language) {
                loadedLanguage = null
                updateCandidates()
            }
        } catch (e: Exception) {
            error = e
        }
        refreshDownloads()
    }

    /** Refresh which languages are downloaded. */
    fun refreshDownloads() {
        downloadedLanguages = langlot.downloadedLanguages.toSet()
    }

    /**
     * Apply a candidate to the text.
     *
     * This erases as many glyphs as the candidate says, then inserts the candidate and a trailing space.
     */
    fun apply(candidate: LanglotCandidate) {
        val current = text.text
        val count = minOf(candidate.backspaceCount, current.codePointCount(0, current.length))
        val end = current.offsetByCodePoints(current.length, -count)
        val result = current.substring(0, end) + candidate.text + " "
        updateText(TextFieldValue(result, TextRange(result.length)))
    }

    /** Whether the next word starts a new sentence. */
    private val isCapitalizedInput: Boolean
        get() {
            val current = text.text
            val last = current.trim(' ').lastOrNull() ?: return true
            val isCurrentWordEmpty = current.lastOrNull()?.isWhitespace() ?: true
            return isCurrentWordEmpty && last in ".!?"
        }

    /** Register the license, if it isn't already registered. */
    private suspend fun registerLicense() {
        if (isLicenseRegistered) return
        Langlot.registerLicense(getApplication(), LanglotLicenseType.LicenseKey(licenseKey))
        isLicenseRegistered = true
    }

    private fun updateCandidates() {
        try {
            candidates = langlot.predict(text.text, isCapitalizedInput)
        } catch (e: Exception) {
            candidates = emptyList()
            error = e
        }
    }

    private fun storedLanguage(): LanglotLanguage =
        preferences.getString(LANGUAGE_KEY, null)?.let(LanglotLanguage::fromId)
            ?: LanglotLanguage.fromLocale(Locale.getDefault())
            ?: LanglotLanguage.EnglishUS

    override fun onCleared() {
        langlot.unloadLanguage()
    }

    private companion object {
        const val LANGUAGE_KEY = "language"
    }
}
