package com.example.hastashilpa.data.local

import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.database.MarketplaceProductEntity

object BambooDesignMappers {
    fun toDesignEntities(rows: List<BambooDesignRow>): List<DesignEntity> =
        rows.map { row ->
            DesignEntity(
                id = row.id,
                title = row.title,
                category = row.category,
                material = row.material,
                laborHours = row.laborHours,
                bambooPoles = row.bambooPoles,
                localMaterialCost = row.localMaterialCost,
                suggestedPrice = row.suggestedPrice,
                dimensions = row.dimensions,
                description = row.description,
                imageUrl = row.imageUrl,
                blueprintImageUrl = row.blueprintImageUrl,
                blueprintPdfUrl = row.blueprintPdfUrl,
            )
        }

    fun toMarketplaceEntities(rows: List<BambooDesignRow>): List<MarketplaceProductEntity> =
        rows.map { row ->
            MarketplaceProductEntity(
                id = row.id,
                title = row.title,
                category = row.category,
                material = row.material,
                laborHours = row.laborHours,
                bambooPoles = row.bambooPoles,
                localMaterialCost = row.localMaterialCost,
                suggestedPrice = row.suggestedPrice,
                dimensions = row.dimensions,
                description = row.description,
                imageUrl = row.imageUrl,
                blueprintImageUrl = row.blueprintImageUrl,
                blueprintPdfUrl = row.blueprintPdfUrl,
                artisanName = "HastaShilpa Artisan Collective",
            )
        }
}
