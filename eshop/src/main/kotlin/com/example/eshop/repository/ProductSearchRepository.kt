package com.example.eshop.repository

import org.springframework.stereotype.Repository
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext

interface ProductSearchRepository {
    fun searchAdvanced(
        query: String?,
        categories: List<String>,
        minPrice: Double?,
        maxPrice: Double?,
        minRating: Double?,
        userLat: Double?,
        userLon: Double?,
        maxDistanceKm: Double?,
        sortBy: String?
    ): List<ProductSearchRow>
}

data class ProductSearchRow(
    val id: Long,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String?,
    val category: String,
    val stockQuantity: Int,
    val storeId: Long,
    val isActive: Boolean,
    val createdAt: String,
    val storeRating: Double?,
    val distanceKm: Double?
)

@Repository
class ProductSearchRepositoryImpl(
    @PersistenceContext private val entityManager: EntityManager
) : ProductSearchRepository {

    override fun searchAdvanced(
        query: String?,
        categories: List<String>,
        minPrice: Double?,
        maxPrice: Double?,
        minRating: Double?,
        userLat: Double?,
        userLon: Double?,
        maxDistanceKm: Double?,
        sortBy: String?
    ): List<ProductSearchRow> {
        val params = mutableMapOf<String, Any?>()
        val sql = StringBuilder()

        sql.append(
            """
            SELECT * FROM (
                SELECT
                    p.id,
                    p.name,
                    p.description,
                    p.price,
                    p.image_url,
                    p.category,
                    p.stock_quantity,
                    p.store_id,
                    p.is_active,
                    p.created_at,
                    s.rating AS store_rating,
                    CASE
                        WHEN :userLat IS NOT NULL AND :userLon IS NOT NULL AND s.latitude IS NOT NULL AND s.longitude IS NOT NULL THEN
                            (6371 * acos(
                                cos(radians(:userLat)) * cos(radians(s.latitude)) *
                                cos(radians(s.longitude) - radians(:userLon)) +
                                sin(radians(:userLat)) * sin(radians(s.latitude))
                            ))
                        ELSE NULL
                    END AS distance_km
                FROM products p
                JOIN stores s ON p.store_id = s.id
                WHERE p.is_active = true
            """.trimIndent()
        )

        params["userLat"] = userLat
        params["userLon"] = userLon

        if (!query.isNullOrBlank()) {
            sql.append(" AND to_tsvector('simple', coalesce(p.name,'') || ' ' || coalesce(p.description,'')) @@ plainto_tsquery('simple', :query)")
            params["query"] = query
        }

        if (categories.isNotEmpty()) {
            sql.append(" AND (")
            categories.forEachIndexed { idx, cat ->
                if (idx > 0) sql.append(" OR ")
                sql.append(" p.category ILIKE :cat$idx")
                params["cat$idx"] = cat
            }
            sql.append(")")
        }

        if (minPrice != null) {
            sql.append(" AND p.price >= :minPrice")
            params["minPrice"] = minPrice
        }
        if (maxPrice != null) {
            sql.append(" AND p.price <= :maxPrice")
            params["maxPrice"] = maxPrice
        }
        if (minRating != null) {
            sql.append(" AND s.rating IS NOT NULL AND s.rating >= :minRating")
            params["minRating"] = minRating
        }

        sql.append(") as q ")

        if (maxDistanceKm != null) {
            sql.append(" WHERE q.distance_km IS NOT NULL AND q.distance_km <= :maxDistanceKm")
            params["maxDistanceKm"] = maxDistanceKm
        }

        val orderBy = when (sortBy?.lowercase()) {
            "priceasc" -> "q.price ASC"
            "pricedesc" -> "q.price DESC"
            "newest" -> "q.created_at DESC"
            "distance" -> "q.distance_km ASC NULLS LAST"
            "popularity" -> "COALESCE(q.store_rating, 0) DESC, q.created_at DESC"
            else -> "COALESCE(q.store_rating, 0) DESC, q.created_at DESC"
        }
        sql.append(" ORDER BY $orderBy")

        val queryObj = entityManager.createNativeQuery(sql.toString())
        params.forEach { (k, v) -> queryObj.setParameter(k, v) }

        @Suppress("UNCHECKED_CAST")
        val rows = queryObj.resultList as List<Array<Any?>>
        return rows.map { row ->
            ProductSearchRow(
                id = (row[0] as Number).toLong(),
                name = row[1] as String,
                description = row[2] as String,
                price = (row[3] as Number).toDouble(),
                imageUrl = row[4] as String?,
                category = row[5] as String,
                stockQuantity = (row[6] as Number).toInt(),
                storeId = (row[7] as Number).toLong(),
                isActive = row[8] as Boolean,
                createdAt = row[9].toString(),
                storeRating = (row[10] as Number?)?.toDouble(),
                distanceKm = (row[11] as Number?)?.toDouble()
            )
        }
    }
}
