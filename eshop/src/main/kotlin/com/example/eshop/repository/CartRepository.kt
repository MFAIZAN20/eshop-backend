package com.example.eshop.repository

import com.example.eshop.entity.CartEntity
import com.example.eshop.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface CartRepository : JpaRepository<CartEntity, Long> {
    fun findByUser(user: UserEntity): Optional<CartEntity>
}
