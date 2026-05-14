package com.example.finalproject.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class PoemRepository(private val context: Context) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // Add this line to cache the poems once loaded
    private var cachedPoems: List<Poem>? = null

    suspend fun getAllPoems(): List<Poem> = withContext(Dispatchers.IO) {
        // Only read from assets if we haven't already
        cachedPoems ?: try {
            val jsonString = context.assets.open("poems.json").bufferedReader().use { it.readText() }
            val listType = Types.newParameterizedType(List::class.java, Poem::class.java)
            val adapter = moshi.adapter<List<Poem>>(listType)
            val poems = adapter.fromJson(jsonString) ?: emptyList()
            cachedPoems = poems
            poems
        } catch (e: Exception) {
            android.util.Log.e("PoemRepository", "Error loading poems", e)
            emptyList()
        }
    }

    suspend fun getPoemOfTheDay(): Poem? {
        val poems = getAllPoems()
        if (poems.isEmpty()) return null
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return poems[dayOfYear % poems.size]
    }
}