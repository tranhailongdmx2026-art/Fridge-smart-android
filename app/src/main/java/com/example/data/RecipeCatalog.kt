package com.example.data

import java.text.Normalizer
import java.util.Locale

data class RecipeSuggestion(
    val name: String,
    val keys: List<String>,
    val description: String = "",
    val tip: String = ""
)

data class RecipeMatchResult(
    val recipe: RecipeSuggestion,
    val matchedKeys: List<String>,
    val missingKeys: List<String>
) {
    val isExactMatch: Boolean get() = missingKeys.isEmpty()
}

object RecipeCatalog {
    // Includes all 5 original recipes from the Fridge Smart HTML prototype plus extra everyday Vietnamese dishes
    val recipes: List<RecipeSuggestion> = listOf(
        RecipeSuggestion(
            name = "Trứng xào cà chua",
            keys = listOf("trứng", "cà chua"),
            description = "Món cơm nhà nhanh gọn, giàu đạm và dễ ăn.",
            tip = "Xào cà chua mềm ra nước trước rồi mới đổ trứng vào đảo nhẹ."
        ),
        RecipeSuggestion(
            name = "Canh rau cải",
            keys = listOf("rau cải"),
            description = "Canh thanh mát giúp cân bằng bữa ăn gia đình.",
            tip = "Cho rau vào khi nước sôi bùng và tắt bếp sớm để giữ màu xanh."
        ),
        RecipeSuggestion(
            name = "Trứng chiên rau",
            keys = listOf("trứng", "rau"),
            description = "Trứng chiên thơm mềm kết hợp rau tươi băm nhỏ.",
            tip = "Vắt nhẹ rau sau khi rửa để trứng chiên không bị ướt."
        ),
        RecipeSuggestion(
            name = "Rau củ xào",
            keys = listOf("rau", "cà rốt", "bắp cải"),
            description = "Đĩa rau xào giòn ngọt, nhiều chất xơ.",
            tip = "Cho cà rốt vào xào trước vì lâu chín hơn bắp cải."
        ),
        RecipeSuggestion(
            name = "Canh cà chua trứng",
            keys = listOf("cà chua", "trứng"),
            description = "Canh mây trứng ấm bụng, nấu xong trong 10 phút.",
            tip = "Rót trứng theo vòng tròn nhỏ khi canh sôi nhẹ để tạo vân đẹp."
        ),
        RecipeSuggestion(
            name = "Thịt kho trứng",
            keys = listOf("thịt", "trứng"),
            description = "Món mặn đậm đà rất hợp dùng với cơm nóng.",
            tip = "Rim lửa nhỏ để thịt mềm và trứng thấm gia vị đều."
        ),
        RecipeSuggestion(
            name = "Canh cà chua thịt bằm",
            keys = listOf("cà chua", "thịt"),
            description = "Nước canh chua dịu, ngọt tự nhiên từ thịt.",
            tip = "Xào sơ thịt với đầu hành cho thơm trước khi thêm nước."
        ),
        RecipeSuggestion(
            name = "Đậu hũ sốt cà chua",
            keys = listOf("đậu hũ", "cà chua"),
            description = "Món chay mặn đều ngon, tiết kiệm thời gian.",
            tip = "Áp chảo vàng nhẹ miếng đậu trước khi sốt để không bị nát."
        ),
        RecipeSuggestion(
            name = "Cá kho cà chua",
            keys = listOf("cá", "cà chua"),
            description = "Món cá đậm vị, sốt cà chua sánh mịn.",
            tip = "Ướp cá sơ với tiêu và gừng giúp món ăn thơm ngon hơn."
        ),
        RecipeSuggestion(
            name = "Bắp cải xào cà rốt",
            keys = listOf("bắp cải", "cà rốt"),
            description = "Giòn ngọt tự nhiên, thích hợp ăn kèm các món kho.",
            tip = "Xào lửa lớn và đảo nhanh tay để rau giữ độ giòn."
        )
    )

    private val viLocale = Locale("vi", "VN")

    fun normalize(text: String): String {
        val lower = text.trim().lowercase(viLocale)
        val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('đ', 'd')
            .replace('Đ', 'd')
    }

    fun findMatches(rawInput: String): List<RecipeMatchResult> {
        val userTokens = rawInput
            .split(",", ";", "\n")
            .map { it.trim().lowercase(viLocale) }
            .filter { it.isNotEmpty() }

        if (userTokens.isEmpty()) return emptyList()

        val normalizedTokens = userTokens.map { normalize(it) }

        return recipes.mapNotNull { recipe ->
            val matched = mutableListOf<String>()
            val missing = mutableListOf<String>()

            for (key in recipe.keys) {
                val keyLower = key.lowercase(viLocale)
                val keyNorm = normalize(key)
                val isHit = userTokens.indices.any { idx ->
                    val rawToken = userTokens[idx]
                    val normToken = normalizedTokens[idx]
                    rawToken.contains(keyLower) ||
                        keyLower.contains(rawToken) ||
                        normToken.contains(keyNorm) ||
                        keyNorm.contains(normToken)
                }
                if (isHit) {
                    matched.add(key)
                } else {
                    missing.add(key)
                }
            }

            if (matched.isNotEmpty()) {
                RecipeMatchResult(
                    recipe = recipe,
                    matchedKeys = matched,
                    missingKeys = missing
                )
            } else {
                null
            }
        }.sortedWith(
            compareByDescending<RecipeMatchResult> { it.isExactMatch }
                .thenBy { it.missingKeys.size }
                .thenByDescending { it.matchedKeys.size }
        )
    }
}
