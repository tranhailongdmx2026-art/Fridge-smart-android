package com.example.data

import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class FoodRepository(private val foodDao: FoodDao) {
    val allItems: Flow<List<FoodItem>> = foodDao.observeAll()

    suspend fun saveItem(item: FoodItem) {
        foodDao.insert(item)
    }

    suspend fun setUsed(id: String, used: Boolean) {
        foodDao.setUsed(id, used)
    }

    suspend fun deleteById(id: String) {
        foodDao.deleteById(id)
    }

    suspend fun replaceAll(items: List<FoodItem>) {
        foodDao.replaceAll(items)
    }

    suspend fun exportToJson(): String {
        val items = foodDao.getAllSnapshot()
        return serializeToJson(items)
    }

    fun serializeToJson(items: List<FoodItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("quantity", item.quantity)
                put("category", item.category)
                put("added", item.added)
                put("expiry", item.expiry)
                put("note", item.note)
                put("used", item.used)
            }
            array.put(obj)
        }
        return array.toString(2)
    }

    fun parseFromJson(rawJson: String): Result<List<FoodItem>> = runCatching {
        val trimmed = rawJson.trim()
        if (!trimmed.startsWith("[")) {
            throw IllegalArgumentException("Invalid JSON array")
        }
        val array = JSONArray(trimmed)
        val parsed = mutableListOf<FoodItem>()
        val seenIds = mutableSetOf<String>()
        val fallbackToday = DateUtils.todayIso()

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.optString("name", "").trim()
            if (name.isEmpty()) continue

            val rawId = obj.optString("id", "").trim()
            var id = rawId.ifEmpty { "${System.currentTimeMillis()}_$i" }
            while (seenIds.contains(id)) {
                id = "${id}_$i"
            }
            seenIds.add(id)

            val addedRaw = obj.optString("added", "").trim()
            val expiryRaw = obj.optString("expiry", "").trim()
            val added = if (DateUtils.isValidIso(addedRaw)) addedRaw else fallbackToday
            val expiry = if (DateUtils.isValidIso(expiryRaw)) expiryRaw else added

            parsed.add(
                FoodItem(
                    id = id,
                    name = name.take(60),
                    quantity = obj.optString("quantity", "").trim(),
                    category = obj.optString("category", FoodCategory.OTHER.displayName)
                        .trim()
                        .ifEmpty { FoodCategory.OTHER.displayName },
                    added = added,
                    expiry = expiry,
                    note = obj.optString("note", "").trim().take(120),
                    used = obj.optBoolean("used", false)
                )
            )
        }
        parsed
    }
}
