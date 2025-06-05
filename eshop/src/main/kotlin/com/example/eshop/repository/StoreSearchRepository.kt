package com.example.eshop.repository

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.stereotype.Repository

interface StoreSearchRepository {
    fun findNearby(
        userLat: Double,
        userLon: Double,
        maxDistanceKm: Double?,
        minRating: Double?
    ): List<StoreNearbyRow>
}

data class StoreNearbyRow(
    val id: Long,
    val name: String,
    val description: String?,
    val ownerId: Long?,
    val category: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val phone: String?,
    val email: String?,
    val imageUrl: String?,
    val rating: Double?,
    val isActive: Boolean,
    val openingTime: String?,
    val closingTime: String?,
    val deliveryFee: Double?,
    val minimumOrder: Double?,
    val createdAt: String,
    val distanceKm: Double?
)

@Repository
class StoreSearchRepositoryImpl(
    @PersistenceContext private val entityManager: EntityManager
) : StoreSearchRepository {
    override fun findNearby(
        userLat: Double,
        userLon: Double,
        maxDistanceKm: Double?,
        minRating: Double?
    ): List<StoreNearbyRow> {
        val params = mutableMapOf<String, Any?>(
            "userLat" to userLat,
            "userLon" to userLon
        )
        val sql = StringBuilder(
            """
            SELECT * FROM (
                SELECT
                    s.id,
                    s.name,
                    s.description,
                    s.owner_id,
                    s.category,
                    s.address,
                    s.latitude,
                    s.longitude,
                    s.phone,
                    s.email,
                    s.image_url,
                    s.rating,
                    s.is_active,
                    s.opening_time,
                    s.closing_time,
                    s.delivery_fee,
                    s.minimum_order,
                    s.created_at,
                    CASE
                        WHEN s.latitude IS NOT NULL AND s.longitude IS NOT NULL THEN
                            (6371 * acos(
                                cos(radians(:userLat)) * cos(radians(s.latitude)) *
                                cos(radians(s.longitude) - radians(:userLon)) +
                                sin(radians(:userLat)) * sin(radians(s.latitude))
                            ))
                        ELSE NULL
                    END AS distance_km
                FROM stores s
                WHERE s.is_active = true
            """.trimIndent()
        )

        if (minRating != null) {
            sql.append(" AND s.rating IS NOT NULL AND s.rating >= :minRating")
            params["minRating"] = minRating
        }

        sql.append(" ) as q ")

        if (maxDistanceKm != null) {
            sql.append(" WHERE q.distance_km IS NOT NULL AND q.distance_km <= :maxDistanceKm")
            params["maxDistanceKm"] = maxDistanceKm
        }

        sql.append(" ORDER BY q.distance_km ASC NULLS LAST, COALESCE(q.rating, 0) DESC")

        val q = entityManager.createNativeQuery(sql.toString())
        params.forEach { (k, v) -> q.setParameter(k, v) }

        @Suppress("UNCHECKED_CAST")
        val rows = q.resultList as List<Array<Any?>>
        return rows.map { row ->
            StoreNearbyRow(
                id = (row[0] as Number).toLong(),
                name = row[1] as String,
                description = row[2] as String?,
                ownerId = (row[3] as Number?)?.toLong(),
                category = row[4] as String,
                address = row[5] as String,
                latitude = (row[6] as Number?)?.toDouble(),
                longitude = (row[7] as Number?)?.toDouble(),
                phone = row[8] as String?,
                email = row[9] as String?,
                imageUrl = row[10] as String?,
                rating = (row[11] as Number?)?.toDouble(),
                isActive = row[12] as Boolean,
                openingTime = row[13] as String?,
                closingTime = row[14] as String?,
                deliveryFee = (row[15] as Number?)?.toDouble(),
                minimumOrder = (row[16] as Number?)?.toDouble(),
                createdAt = row[17].toString(),
                distanceKm = (row[18] as Number?)?.toDouble()
            )
        }
    }
}
