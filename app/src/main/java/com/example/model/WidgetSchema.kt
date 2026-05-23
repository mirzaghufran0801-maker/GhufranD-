package com.example.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WidgetSchema(
    val type: String, // "Column", "Row", "Box", "Text", "Button", "Image", "Spacer", "Card", "Icon"
    val text: String? = null,
    val icon: String? = null,
    val color: String? = null, // Can be hex like "#FF0000" or simple names
    val backgroundColor: String? = null,
    val imageUrl: String? = null,
    val width: String? = null, // "fill", "wrap", "XXdp"
    val height: String? = null, // "fill", "wrap", "XXdp"
    val weight: Float? = null,
    val padding: String? = null, // "XXdp"
    val cornerRadius: String? = null, // "XXdp"
    val horizontalArrangement: String? = null, // "Start", "Center", "End", "SpaceBetween", "SpaceAround", "SpaceEvenly"
    val verticalArrangement: String? = null, // "Top", "Center", "Bottom", "SpaceBetween", "SpaceAround", "SpaceEvenly"
    val horizontalAlignment: String? = null, // "Start", "Center", "End"
    val verticalAlignment: String? = null, // "Top", "Center", "Bottom"
    val fontSize: String? = null, // "XXsp"
    val fontWeight: String? = null, // "Normal", "Bold", "Medium", "Light"
    val children: List<WidgetSchema>? = null,
)
