
package com.example.pravdailipey

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CustomWheel(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val drinks: List<String> = emptyList()
)

object CustomWheelStorage {

    private const val PREFS = "custom_wheels"
    private const val KEY = "saved_wheels"

    fun load(context: Context): List<CustomWheel> {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val raw = prefs.getString(KEY, null) ?: return emptyList()

        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<CustomWheel>()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val drinksArray = item.getJSONArray("drinks")
                val drinks = mutableListOf<String>()

                for (j in 0 until drinksArray.length()) {
                    drinks.add(drinksArray.getString(j))
                }

                result.add(
                    CustomWheel(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        drinks = drinks
                    )
                )
            }

            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, wheels: List<CustomWheel>) {
        val array = JSONArray()

        wheels.forEach { wheel ->
            val drinksArray = JSONArray()

            wheel.drinks.forEach {
                drinksArray.put(it)
            }

            val item = JSONObject().apply {
                put("id", wheel.id)
                put("name", wheel.name)
                put("drinks", drinksArray)
            }

            array.put(item)
        }

        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KEY, array.toString())
            .apply()
    }
}
