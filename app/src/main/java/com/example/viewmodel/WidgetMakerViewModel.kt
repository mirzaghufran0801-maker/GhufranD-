package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.gemini.*
import com.example.model.WidgetSchema
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WidgetState {
    object Idle : WidgetState()
    object Loading : WidgetState()
    data class Success(val widgetId: String, val rootWidget: WidgetSchema) : WidgetState()
    data class Error(val message: String) : WidgetState()
}

class WidgetMakerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<WidgetState>(WidgetState.Idle)
    val uiState: StateFlow<WidgetState> = _uiState.asStateFlow()

    fun generateWidget(prompt: String) {
        if (prompt.isBlank()) return
        _uiState.value = WidgetState.Loading
        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    _uiState.value = WidgetState.Error("API Key is missing. Configure it in Secrets.")
                    return@launch
                }

                val schemaPrompt = """
                    You are an expert Android Compose UI designer. 
                    The user wants you to generate a UI widget based on their description.
                    
                    Return ONLY a JSON object representing the root widget. DO NOT wrap with ```json or any other formatting. Just bare JSON.
                    
                    The JSON must match this structure:
                    {
                      "type": "Column | Row | Box | Card | Text | Button | Icon | Spacer",
                      "text": "optional text for Text/Button",
                      "icon": "optional icon name for Icon/Button (e.g. home, settings, person, star, favorite, add, edit, delete, done, search, email, call, info, warning)",
                      "color": "optional color hex like #FF0000 or names like red, blue",
                      "backgroundColor": "optional background color hex or name",
                      "width": "fill or wrap or 100dp",
                      "height": "fill or wrap or 100dp",
                      "weight": optional float for child in row/col,
                      "padding": "optional padding like 16dp",
                      "cornerRadius": "optional like 8dp",
                      "horizontalArrangement": "Start | Center | End | SpaceBetween | SpaceAround | SpaceEvenly",
                      "verticalArrangement": "Top | Center | Bottom | SpaceBetween | SpaceAround | SpaceEvenly",
                      "horizontalAlignment": "Start | Center | End",
                      "verticalAlignment": "Top | Center | Bottom",
                      "fontSize": "optional like 16sp",
                      "fontWeight": "Normal | Bold | Medium | Light",
                      "children": [ array of child items matching this structure ]
                    }
                    
                    User prompt: ${prompt}
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = schemaPrompt)))),
                    generationConfig = GenerationConfig(
                        responseMimeType = "application/json",
                        temperature = 0.7f
                    )
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (responseText == null) {
                    _uiState.value = WidgetState.Error("Failed to get response from Gemini")
                    return@launch
                }
                
                // Parse JSON using Moshi
                val adapter = RetrofitClient.moshi.adapter(WidgetSchema::class.java)
                val cleanResponse = responseText.replace("```json", "").replace("```", "").trim()
                val widgetSchema = adapter.fromJson(cleanResponse)
                
                if (widgetSchema != null) {
                    _uiState.value = WidgetState.Success(java.util.UUID.randomUUID().toString(), widgetSchema)
                } else {
                    _uiState.value = WidgetState.Error("Failed to parse the generated UI output.")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = WidgetState.Error("Error: ${e.message}")
            }
        }
    }
}
