package com.example.flagguessing.data

import android.content.Context
import com.example.flagguessing.model.Country
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AssetDataLoader(private val context: Context) {

    fun loadCountriesFromAssets(fileName: String = "countries_data.json"): List<Country> {
        return try {
            val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<Country>>() {}.type
            Gson().fromJson(jsonString, listType) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
