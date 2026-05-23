package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.text.Text
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import com.example.model.WidgetSchema
import com.example.gemini.RetrofitClient

class DynamicGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val json = WidgetStorage.getWidgetSchema(context)
        var widgetSchema: WidgetSchema? = null
        if (json != null) {
            try {
                widgetSchema = RetrofitClient.moshi.adapter(WidgetSchema::class.java).fromJson(json)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        provideContent {
            if (widgetSchema != null) {
                RenderGlanceWidget(widgetSchema)
            } else {
                Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No widget configured")
                }
            }
        }
    }
}
