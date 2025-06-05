package com.example.eshop.repository

import com.example.eshop.entity.OrderEntity
import com.example.eshop.entity.OrderItemEntity
import org.springframework.data.jpa.repository.JpaRepository

interface OrderItemRepository : JpaRepository<OrderItemEntity, Long> {
    fun findByOrder(order: OrderEntity): List<OrderItemEntity>
}
