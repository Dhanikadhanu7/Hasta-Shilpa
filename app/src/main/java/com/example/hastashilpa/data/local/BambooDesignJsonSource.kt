package com.example.hastashilpa.data.local

import android.content.Context
import org.json.JSONArray

data class BambooDesignRow(
    val id: String,
    val title: String,
    val category: String,
    val material: String,
    val laborHours: Double,
    val bambooPoles: Int,
    val localMaterialCost: Double,
    val suggestedPrice: Double,
    val dimensions: String,
    val description: String,
    val imageUrl: String,
    val blueprintImageUrl: String,
    val blueprintPdfUrl: String,
)

class BambooDesignJsonSource(
    private val context: Context,
    private val assetPath: String = "bamboo_designs.json",
) {
    fun readRows(limit: Int? = null): List<BambooDesignRow> {
        val content = context.assets.open(assetPath).bufferedReader().use { it.readText() }
        val json = JSONArray(content)
        val max = limit?.coerceAtMost(json.length()) ?: json.length()
        val items = ArrayList<BambooDesignRow>(max)
        for (i in 0 until max) {
            val row = json.getJSONObject(i)
            items.add(
                BambooDesignRow(
                    id = row.optString("id").ifBlank { "design-$i" },
                    title = row.optString("title"),
                    category = row.optString("category"),
                    material = row.optString("material"),
                    laborHours = row.optDouble("laborHours", 0.0),
                    bambooPoles = row.optInt("bambooPoles", 0),
                    localMaterialCost = row.optDouble("localMaterialCost", 0.0),
                    suggestedPrice = row.optDouble("suggestedPrice", 0.0),
                    dimensions = row.optString("dimensions"),
                    description = row.optString("description"),
                    imageUrl = row.optString("imageUrl"),
                    blueprintImageUrl = row.optString("blueprintImageUrl"),
                    blueprintPdfUrl = row.optString("blueprintPdfUrl"),
                ),
            )
        }
        return items
    }
}
