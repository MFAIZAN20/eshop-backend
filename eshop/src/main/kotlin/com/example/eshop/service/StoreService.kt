package com.example.eshop.service

import com.example.eshop.dto.ProductDto
import com.example.eshop.dto.StoreDto
import com.example.eshop.entity.StoreEntity
import com.example.eshop.repository.ProductRepository
import com.example.eshop.repository.StoreRepository
import com.example.eshop.repository.StoreSearchRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class StoreService(
    private val storeRepository: StoreRepository,
    private val productRepository: ProductRepository,
    private val storeSearchRepository: StoreSearchRepository
) {

    fun listStores(): List<StoreDto> = storeRepository.findAll().map { it.toDto() }

    fun getStore(id: Long): StoreDto? = storeRepository.findById(id).orElse(null)?.toDto()

    fun getProductsForStore(storeId: Long): List<ProductDto> {
        val store = storeRepository.findById(storeId).orElse(null) ?: return emptyList()
        return productRepository.findByStore(store).map { it.toDto() }
    }

    fun getProduct(id: Long): ProductDto? = productRepository.findById(id).orElse(null)?.toDto()

    fun searchProducts(query: String?, category: String?): List<ProductDto> {
        if (query.isNullOrBlank() && category.isNullOrBlank()) {
            return productRepository.findAll().map { it.toDto() }
        }
        return when {
            !query.isNullOrBlank() -> productRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query)
                .map { it.toDto() }
            else -> productRepository.findByCategoryIgnoreCase(category!!).map { it.toDto() }
        }
    }

    fun nearbyStores(
        userLat: Double,
        userLon: Double,
        maxDistanceKm: Double?,
        minRating: Double?
    ): List<StoreDto> {
        val rows = storeSearchRepository.findNearby(
            userLat = userLat,
            userLon = userLon,
            maxDistanceKm = maxDistanceKm,
            minRating = minRating
        )
        return rows.map { row ->
            StoreDto(
                id = row.id,
                name = row.name,
                description = row.description,
                ownerId = row.ownerId ?: 0,
                category = row.category,
                address = row.address,
                latitude = row.latitude,
                longitude = row.longitude,
                phone = row.phone ?: "",
                email = row.email,
                imageUrl = row.imageUrl,
                rating = row.rating,
                isActive = row.isActive,
                openingTime = row.openingTime,
                closingTime = row.closingTime,
                deliveryFee = row.deliveryFee,
                minimumOrder = row.minimumOrder,
                createdAt = row.createdAt,
                distanceKm = row.distanceKm
            )
        }
    }

    private fun StoreEntity.toDto() = StoreDto(
        id = id,
        name = name,
        description = description,
        ownerId = owner?.id ?: 0,
        category = category,
        address = address,
        latitude = latitude,
        longitude = longitude,
        phone = phone ?: "",
        email = email,
        imageUrl = imageUrl,
        rating = rating,
        isActive = isActive,
        openingTime = openingTime,
        closingTime = closingTime,
        deliveryFee = deliveryFee?.toDouble(),
        minimumOrder = minimumOrder?.toDouble(),
        createdAt = createdAt.toString(),
        distanceKm = null
    )

    private fun com.example.eshop.entity.ProductEntity.toDto() = ProductDto(
        id = id,
        name = name,
        description = description,
        price = price.toDouble(),
        imageUrl = imageUrl,
        category = category,
        stockQuantity = stockQuantity,
        storeId = store?.id ?: 0,
        isActive = isActive,
        createdAt = createdAt.toString()
    )
}
