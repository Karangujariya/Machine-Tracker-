package com.example.i18n

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.InputStreamReader

class LocalizationManager(private val context: Context) {
    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val enMap = mutableMapOf<String, String>()
    private val guMap = mutableMapOf<String, String>()

    init {
        loadLanguage("en", enMap)
        loadLanguage("gu", guMap)
    }

    private fun loadLanguage(code: String, targetMap: MutableMap<String, String>) {
        try {
            val assetPath = "locales/$code.json"
            val inputStream = context.assets.open(assetPath)
            val reader = InputStreamReader(inputStream)
            val jsonString = reader.readText()
            reader.close()
            val jsonObject = JSONObject(jsonString)
            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                targetMap[key] = jsonObject.optString(key, "")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setLanguage(languageCode: String) {
        if (languageCode == "en" || languageCode == "gu") {
            _currentLanguage.value = languageCode
        }
    }

    fun toggleLanguage() {
        if (_currentLanguage.value == "en") {
            setLanguage("gu")
        } else {
            setLanguage("en")
        }
    }

    fun t(key: String, default: String = ""): String {
        val activeMap = if (_currentLanguage.value == "gu") guMap else enMap
        return activeMap[key] ?: enMap[key] ?: if (default.isNotEmpty()) default else key
    }
}
