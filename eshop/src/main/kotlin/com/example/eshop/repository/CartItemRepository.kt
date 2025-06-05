package com.example.eshop.repository

import com.example.eshop.entity.CartEntity
import com.example.eshop.entity.CartItemEntity
import org.springframework.data.jpa.repository.JpaRepository

interface CartItemRepository : JpaRepository<CartItemEntity, Long> {
    fun findByCart(cart: CartEntity): List<CartItemEntity>
    fun findByCartId(cartId: Long): List<CartItemEntity>
}
