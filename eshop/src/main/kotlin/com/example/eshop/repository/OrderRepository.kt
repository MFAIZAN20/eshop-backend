package com.example.eshop.repository

import com.example.eshop.entity.OrderEntity
import com.example.eshop.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository

interface OrderRepository : JpaRepository<OrderEntity, Long> {
    fun findByCustomerOrderByIdDesc(customer: UserEntity): List<OrderEntity>
    fun findByDriverOrderByIdDesc(driver: UserEntity): List<OrderEntity>
    fun findByStatusIgnoreCase(status: String): List<OrderEntity>
    fun findByFulfillmentStatus(status: String): List<OrderEntity>
}
