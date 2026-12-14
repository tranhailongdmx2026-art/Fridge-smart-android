package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey val id: String,
    val name: String,
    val quantity: String = "",
    val category: String = FoodCategory.OTHER.displayName,
    val added: String,
    val expiry: String,
    val note: String = "",
    val used: Boolean = false
)

enum class FoodCategory(val displayName: String) {
    PRODUCE("Rau củ, trái cây"),
    MEAT_FISH("Thịt, cá"),
    DAIRY("Sữa và chế phẩm"),
    EGGS("Trứng"),
    COOKED("Đồ ăn đã chế biến"),
    OTHER("Khác");

    companion object {
        val allNames: List<String> = entries.map { it.displayName }

        fun fromDisplayName(value: String): FoodCategory {
            return entries.firstOrNull { it.displayName.equals(value.trim(), ignoreCase = true) } ?: OTHER
        }
    }
}

enum class ExpiryStatus(val priority: Int) {
    OK(0),
    SOON(1),
    LATE(2)
}

enum class InventoryFilter {
    ALL,
    SOON,
    LATE,
    OK
}
