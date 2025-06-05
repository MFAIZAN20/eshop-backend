package com.example.eshop.repository

import com.example.eshop.entity.ProductEntity
import com.example.eshop.entity.StoreEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ProductRepository : JpaRepository<ProductEntity, Long> {
    fun findByStore(store: StoreEntity): List<ProductEntity>
    fun findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(name: String, description: String): List<ProductEntity>
    fun findByCategoryIgnoreCase(category: String): List<ProductEntity>
}
