package com.example.widget

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.model.WidgetSchema

@androidx.compose.runtime.Composable
fun RenderGlanceWidget(widget: WidgetSchema, modifier: GlanceModifier = GlanceModifier) {
    var mod = modifier

    // Apply Size
    if (widget.width == "fill") mod = mod.fillMaxWidth()
    else if (widget.width?.endsWith("dp") == true) mod = mod.width(widget.width.replace("dp", "").toFloat().dp)

    if (widget.height == "fill") mod = mod.fillMaxHeight()
    else if (widget.height?.endsWith("dp") == true) mod = mod.height(widget.height.replace("dp", "").toFloat().dp)

    // Apply Padding
    if (widget.padding != null && widget.padding.endsWith("dp")) {
        mod = mod.padding(widget.padding.replace("dp", "").toFloat().dp)
    }

    // Apply Background
    if (widget.backgroundColor != null) {
        val bgColor = parseColor(widget.backgroundColor)
        if (bgColor != null) {
            // Note: Glance background doesn't support easy corner radius without an XML drawable,
            // we'll just apply color for now.
            mod = mod.background(ColorProvider(bgColor))
        }
    }

    when (widget.type) {
        "Column" -> {
            Column(
                modifier = mod,
                horizontalAlignment = parseHorizontalAlignment(widget.horizontalAlignment),
                verticalAlignment = parseVerticalAlignment(widget.verticalArrangement) // Arr to Align
            ) {
                widget.children?.forEach { child ->
                    RenderGlanceWidget(child)
                }
            }
        }
        "Row" -> {
            Row(
                modifier = mod,
                verticalAlignment = parseVerticalAlignment(widget.verticalAlignment),
                horizontalAlignment = parseHorizontalAlignment(widget.horizontalArrangement) // Arr to Align
            ) {
                widget.children?.forEach { child ->
                    RenderGlanceWidget(child)
                }
            }
        }
        "Box", "Card" -> {
            Box(
                modifier = mod,
                contentAlignment = parseBoxAlignment(widget.horizontalAlignment, widget.verticalAlignment)
            ) {
                widget.children?.forEach { child ->
                    RenderGlanceWidget(child)
                }
            }
        }
        "Text" -> {
            Text(
                text = widget.text ?: "",
                modifier = mod,
                style = TextStyle(
                    color = parseColor(widget.color)?.let { ColorProvider(it) } ?: ColorProvider(Color.Black),
                    fontSize = parseFontSize(widget.fontSize),
                    fontWeight = parseFontWeight(widget.fontWeight)
                )
            )
        }
        "Button" -> {
            // Very simplified button
            Text(
                text = widget.text ?: "Button",
                modifier = mod.padding(8.dp),
                style = TextStyle(
                    color = parseColor(widget.color)?.let { ColorProvider(it) } ?: ColorProvider(Color.White),
                    fontSize = parseFontSize(widget.fontSize),
                    fontWeight = parseFontWeight(widget.fontWeight)
                )
            )
        }
        "Spacer" -> {
            Spacer(modifier = mod)
        }
        else -> {
            Text("Unsupported", modifier = mod)
        }
    }
}

private fun parseColor(colorString: String?): Color? {
    if (colorString == null) return null
    return try {
        if (colorString.startsWith("#")) {
            Color(android.graphics.Color.parseColor(colorString))
        } else {
            when (colorString.lowercase()) {
                "red" -> Color.Red
                "blue" -> Color.Blue
                "green" -> Color.Green
                "black" -> Color.Black
                "white" -> Color.White
                "gray" -> Color.Gray
                "yellow" -> Color.Yellow
                "cyan" -> Color.Cyan
                "magenta" -> Color.Magenta
                else -> null
            }
        }
    } catch (e: Exception) {
        null
    }
}

private fun parseFontSize(sizeString: String?): androidx.compose.ui.unit.TextUnit {
    if (sizeString == null) return androidx.compose.ui.unit.TextUnit.Unspecified
    return if (sizeString.endsWith("sp")) {
        sizeString.replace("sp", "").toFloat().sp
    } else {
        androidx.compose.ui.unit.TextUnit.Unspecified
    }
}

private fun parseFontWeight(weightString: String?): FontWeight? {
    return when (weightString?.lowercase()) {
        "bold" -> FontWeight.Bold
        "medium" -> FontWeight.Medium
        "normal" -> FontWeight.Normal
        else -> null
    }
}

private fun parseHorizontalAlignment(align: String?): Alignment.Horizontal {
    return when (align?.lowercase()) {
        "start" -> Alignment.Horizontal.Start
        "center" -> Alignment.Horizontal.CenterHorizontally
        "end" -> Alignment.Horizontal.End
        else -> Alignment.Horizontal.Start
    }
}

private fun parseVerticalAlignment(align: String?): Alignment.Vertical {
    return when (align?.lowercase()) {
        "top" -> Alignment.Vertical.Top
        "center" -> Alignment.Vertical.CenterVertically
        "bottom" -> Alignment.Vertical.Bottom
        else -> Alignment.Vertical.Top
    }
}

private fun parseBoxAlignment(hAlign: String?, vAlign: String?): Alignment {
    val h = parseHorizontalAlignment(hAlign)
    val v = parseVerticalAlignment(vAlign)
    if (h == Alignment.Start && v == Alignment.Top) return Alignment.TopStart
    if (h == Alignment.CenterHorizontally && v == Alignment.Top) return Alignment.TopCenter
    if (h == Alignment.End && v == Alignment.Top) return Alignment.TopEnd
    if (h == Alignment.Start && v == Alignment.CenterVertically) return Alignment.CenterStart
    if (h == Alignment.CenterHorizontally && v == Alignment.CenterVertically) return Alignment.Center
    if (h == Alignment.End && v == Alignment.CenterVertically) return Alignment.CenterEnd
    if (h == Alignment.Start && v == Alignment.Bottom) return Alignment.BottomStart
    if (h == Alignment.CenterHorizontally && v == Alignment.Bottom) return Alignment.BottomCenter
    if (h == Alignment.End && v == Alignment.Bottom) return Alignment.BottomEnd
    return Alignment.TopStart
}
