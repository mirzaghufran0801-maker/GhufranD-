package com.example.widget

import android.content.Context
import android.content.SharedPreferences

object WidgetStorage {
    private const val PREFS_NAME = "widget_prefs"
    private const val KEY_WIDGET_SCHEMA = "widget_schema_json"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveWidgetSchema(context: Context, json: String) {
        getPrefs(context).edit().putString(KEY_WIDGET_SCHEMA, json).apply()
    }

    fun getWidgetSchema(context: Context): String? {
        return getPrefs(context).getString(KEY_WIDGET_SCHEMA, null)
    }
}
