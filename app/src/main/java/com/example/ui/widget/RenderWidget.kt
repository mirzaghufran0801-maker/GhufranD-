package com.example.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import com.example.model.WidgetSchema

@Composable
fun RenderWidget(widget: WidgetSchema, modifier: Modifier = Modifier) {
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

    // Apply Background & Corner Radius
    if (widget.backgroundColor != null) {
        val bgColor = parseColor(widget.backgroundColor) ?: Color.Transparent
        if (widget.cornerRadius != null && widget.cornerRadius.endsWith("dp")) {
            val radius = widget.cornerRadius.replace("dp", "").toFloat().dp
            mod = mod.background(bgColor, RoundedCornerShape(radius)).clip(RoundedCornerShape(radius))
        } else {
            mod = mod.background(bgColor)
        }
    }

    when (widget.type) {
        "Column" -> {
            Column(
                modifier = mod,
                horizontalAlignment = parseHorizontalAlignment(widget.horizontalAlignment),
                verticalArrangement = parseVerticalArrangement(widget.verticalArrangement)
            ) {
                widget.children?.forEach { child ->
                    var childMod = Modifier as Modifier
                    if (child.weight != null) {
                        childMod = Modifier.weight(child.weight)
                    }
                    RenderWidget(child, childMod)
                }
            }
        }
        "Row" -> {
            Row(
                modifier = mod,
                verticalAlignment = parseVerticalAlignment(widget.verticalAlignment),
                horizontalArrangement = parseHorizontalArrangement(widget.horizontalArrangement)
            ) {
                widget.children?.forEach { child ->
                    var childMod = Modifier as Modifier
                    if (child.weight != null) {
                        childMod = Modifier.weight(child.weight)
                    }
                    RenderWidget(child, childMod)
                }
            }
        }
        "Box" -> {
            Box(
                modifier = mod,
                contentAlignment = parseBoxAlignment(widget.horizontalAlignment, widget.verticalAlignment)
            ) {
                widget.children?.forEach { child ->
                    RenderWidget(child)
                }
            }
        }
        "Card" -> {
            Card(
                modifier = mod,
                shape = widget.cornerRadius?.let { RoundedCornerShape(it.replace("dp", "").toFloat().dp) } ?: CardDefaults.shape,
                colors = CardDefaults.cardColors(containerColor = parseColor(widget.backgroundColor) ?: MaterialTheme.colorScheme.surfaceVariant)
            ) {
                widget.children?.forEach { child ->
                    RenderWidget(child)
                }
            }
        }
        "Text" -> {
            Text(
                text = widget.text ?: "",
                modifier = mod,
                color = parseColor(widget.color) ?: Color.Unspecified,
                fontSize = parseFontSize(widget.fontSize),
                fontWeight = parseFontWeight(widget.fontWeight)
            )
        }
        "Button" -> {
            Button(
                onClick = { /* Demo only */ },
                modifier = mod,
                colors = ButtonDefaults.buttonColors(containerColor = parseColor(widget.backgroundColor) ?: MaterialTheme.colorScheme.primary)
            ) {
                if (widget.icon != null) {
                    Icon(
                        imageVector = parseIcon(widget.icon),
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                Text(
                    text = widget.text ?: "Button",
                    color = parseColor(widget.color) ?: MaterialTheme.colorScheme.onPrimary,
                    fontSize = parseFontSize(widget.fontSize),
                    fontWeight = parseFontWeight(widget.fontWeight)
                )
            }
        }
        "Icon" -> {
            Icon(
                imageVector = parseIcon(widget.icon),
                contentDescription = null,
                modifier = mod,
                tint = parseColor(widget.color) ?: LocalContentColor.current
            )
        }
        "Spacer" -> {
            Spacer(modifier = mod)
        }
        else -> {
            // Unrecognized widget type, render nothing or a fallback
            Text("Unknown: ${widget.type}", color = Color.Red)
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

private fun parseFontSize(sizeString: String?): TextUnit {
    if (sizeString == null) return TextUnit.Unspecified
    return if (sizeString.endsWith("sp")) {
        sizeString.replace("sp", "").toFloat().sp
    } else {
        TextUnit.Unspecified
    }
}

private fun parseFontWeight(weightString: String?): FontWeight? {
    return when (weightString?.lowercase()) {
        "bold" -> FontWeight.Bold
        "medium" -> FontWeight.Medium
        "light" -> FontWeight.Light
        "normal" -> FontWeight.Normal
        else -> null
    }
}

private fun parseHorizontalAlignment(align: String?): Alignment.Horizontal {
    return when (align?.lowercase()) {
        "start" -> Alignment.Start
        "center" -> Alignment.CenterHorizontally
        "end" -> Alignment.End
        else -> Alignment.Start
    }
}

private fun parseVerticalAlignment(align: String?): Alignment.Vertical {
    return when (align?.lowercase()) {
        "top" -> Alignment.Top
        "center" -> Alignment.CenterVertically
        "bottom" -> Alignment.Bottom
        else -> Alignment.Top
    }
}

private fun parseBoxAlignment(hAlign: String?, vAlign: String?): Alignment {
    val h = parseHorizontalAlignment(hAlign)
    val v = parseVerticalAlignment(vAlign)
    return when {
        h == Alignment.Start && v == Alignment.Top -> Alignment.TopStart
        h == Alignment.CenterHorizontally && v == Alignment.Top -> Alignment.TopCenter
        h == Alignment.End && v == Alignment.Top -> Alignment.TopEnd
        h == Alignment.Start && v == Alignment.CenterVertically -> Alignment.CenterStart
        h == Alignment.CenterHorizontally && v == Alignment.CenterVertically -> Alignment.Center
        h == Alignment.End && v == Alignment.CenterVertically -> Alignment.CenterEnd
        h == Alignment.Start && v == Alignment.Bottom -> Alignment.BottomStart
        h == Alignment.CenterHorizontally && v == Alignment.Bottom -> Alignment.BottomCenter
        h == Alignment.End && v == Alignment.Bottom -> Alignment.BottomEnd
        else -> Alignment.TopStart
    }
}

private fun parseHorizontalArrangement(arr: String?): Arrangement.Horizontal {
    return when (arr?.lowercase()) {
        "start" -> Arrangement.Start
        "center" -> Arrangement.Center
        "end" -> Arrangement.End
        "spacebetween" -> Arrangement.SpaceBetween
        "spacearound" -> Arrangement.SpaceAround
        "spaceevenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.Start
    }
}

private fun parseVerticalArrangement(arr: String?): Arrangement.Vertical {
    return when (arr?.lowercase()) {
        "top" -> Arrangement.Top
        "center" -> Arrangement.Center
        "bottom" -> Arrangement.Bottom
        "spacebetween" -> Arrangement.SpaceBetween
        "spacearound" -> Arrangement.SpaceAround
        "spaceevenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.Top
    }
}

private fun parseIcon(iconName: String?): androidx.compose.ui.graphics.vector.ImageVector {
    return when (iconName?.lowercase()) {
        "home" -> Icons.Default.Home
        "settings" -> Icons.Default.Settings
        "person" -> Icons.Default.Person
        "star" -> Icons.Default.Star
        "favorite" -> Icons.Default.Favorite
        "add" -> Icons.Default.Add
        "edit" -> Icons.Default.Edit
        "delete" -> Icons.Default.Delete
        "done" -> Icons.Default.Done
        "search" -> Icons.Default.Search
        "email" -> Icons.Default.Email
        "call" -> Icons.Default.Call
        "info" -> Icons.Default.Info
        "warning" -> Icons.Default.Warning
        else -> Icons.Default.Star
    }
}
