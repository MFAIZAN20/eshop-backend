package com.example.eshop.repository

import com.example.eshop.entity.OrderClaimEntity
import com.example.eshop.entity.OrderEntity
import com.example.eshop.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository

interface OrderClaimRepository : JpaRepository<OrderClaimEntity, Long> {
    fun findByOrderAndStatus(order: OrderEntity, status: String): List<OrderClaimEntity>
    fun findByOrder(order: OrderEntity): List<OrderClaimEntity>
    fun findByDriver(driver: UserEntity): List<OrderClaimEntity>
}
