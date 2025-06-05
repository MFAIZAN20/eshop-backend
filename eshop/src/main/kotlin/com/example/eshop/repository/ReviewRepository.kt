package com.example.eshop.repository

import com.example.eshop.entity.ReviewEntity
import com.example.eshop.entity.StoreEntity
import com.example.eshop.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ReviewRepository : JpaRepository<ReviewEntity, Long> {
    fun findByStore(store: StoreEntity): List<ReviewEntity>
    fun findByStoreAndUser(store: StoreEntity, user: UserEntity): ReviewEntity?
}
