
package com.example.pravdailipey

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CustomCategory(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: Long = 0xFF9B7BFF,
    val questions: List<String> = emptyList()
)

object CustomQuestionStorage {

    private const val PREFS_NAME = "pip_custom_questions"
    private const val KEY_CATEGORIES = "categories"

    fun load(context: Context): List<CustomCategory> {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val saved = prefs.getString(KEY_CATEGORIES, null)
            ?: return emptyList()

        return try {
            val array = JSONArray(saved)

            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                val questionsJson = item.getJSONArray("questions")

                val questions = List(questionsJson.length()) {
                    questionsJson.getString(it)
                }

                CustomCategory(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    color = item.getLong("color"),
                    questions = questions
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(
        context: Context,
        categories: List<CustomCategory>
    ) {
        val array = JSONArray()

        categories.forEach { category ->
            val questionsJson = JSONArray()

            category.questions.forEach { question ->
                questionsJson.put(question)
            }

            val item = JSONObject().apply {
                put("id", category.id)
                put("name", category.name)
                put("color", category.color)
                put("questions", questionsJson)
            }

            array.put(item)
        }

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KEY_CATEGORIES, array.toString())
            .apply()
    }
}
