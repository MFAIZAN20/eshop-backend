package com.example.eshop.service

import com.example.eshop.dto.ProductDto
import com.example.eshop.repository.ProductRepository
import com.example.eshop.repository.ProductSearchRepository
import org.springframework.stereotype.Service

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val productSearchRepository: ProductSearchRepository
) {
    fun listProducts(): List<ProductDto> = productRepository.findAll().map { it.toDto() }

    fun searchProducts(
        query: String?,
        categories: List<String>,
        minPrice: Double?,
        maxPrice: Double?,
        minRating: Double?,
        userLat: Double?,
        userLon: Double?,
        maxDistanceKm: Double?,
        sortBy: String?,
        preferredStoreIds: List<Long> = emptyList()
    ): List<ProductDto> {
        val normalizedCategories = categories.filter { it.isNotBlank() }
        val rows = productSearchRepository.searchAdvanced(
            query = query?.trim().takeUnless { it.isNullOrBlank() },
            categories = normalizedCategories,
            minPrice = minPrice,
            maxPrice = maxPrice,
            minRating = minRating,
            userLat = userLat,
            userLon = userLon,
            maxDistanceKm = maxDistanceKm,
            sortBy = sortBy
        )
        val withPreferred = rows.map { row ->
            ProductDto(
                id = row.id,
                name = row.name,
                description = row.description,
                price = row.price,
                imageUrl = row.imageUrl,
                category = row.category,
                stockQuantity = row.stockQuantity,
                storeId = row.storeId,
                isActive = row.isActive,
                createdAt = row.createdAt,
                storeRating = row.storeRating,
                distanceKm = row.distanceKm,
                preferred = preferredStoreIds.contains(row.storeId)
            )
        }
        return if (preferredStoreIds.isNotEmpty()) {
            withPreferred.sortedWith(
                compareByDescending<ProductDto> { it.preferred == true }
                    .thenComparator { a, b ->
                        when (sortBy?.lowercase()) {
                            "priceasc" -> a.price.compareTo(b.price)
                            "pricedesc" -> b.price.compareTo(a.price)
                            "newest" -> b.createdAt.orEmpty().compareTo(a.createdAt.orEmpty())
                            "distance" -> (a.distanceKm ?: Double.MAX_VALUE).compareTo(b.distanceKm ?: Double.MAX_VALUE)
                            "popularity" -> (b.storeRating ?: 0.0).compareTo(a.storeRating ?: 0.0)
                            else -> 0
                        }
                    }
            )
        } else withPreferred
    }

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
        createdAt = createdAt.toString(),
        storeRating = store?.rating,
        distanceKm = null
    )
}
