package com.example.eshop.service

import com.example.eshop.dto.CartDto
import com.example.eshop.dto.CartItemDto
import com.example.eshop.dto.RemoveFromCartRequest
import com.example.eshop.dto.UpdateCartRequest
import com.example.eshop.entity.CartEntity
import com.example.eshop.entity.CartItemEntity
import com.example.eshop.entity.ProductEntity
import com.example.eshop.entity.UserEntity
import com.example.eshop.repository.CartItemRepository
import com.example.eshop.repository.CartRepository
import com.example.eshop.repository.ProductRepository
import com.example.eshop.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class CartService(
    private val cartRepository: CartRepository,
    private val cartItemRepository: CartItemRepository,
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository
) {

    @Transactional
    fun getOrCreateCart(userId: Long): CartEntity {
        val user = userRepository.findById(userId).orElseThrow()
        return cartRepository.findByUser(user).orElseGet {
            cartRepository.save(CartEntity(user = user))
        }
    }

    fun getCart(userId: Long): CartDto {
        val cart = getOrCreateCart(userId)
        val items = cartItemRepository.findByCartId(cart.id)
        return cart.toDto(items)
    }

    @Transactional
    fun addToCart(userId: Long, productId: Long, quantity: Int): CartDto {
        val cart = getOrCreateCart(userId)
        val product = productRepository.findById(productId).orElseThrow()
        val existing = cart.items.firstOrNull { it.product?.id == productId }
        val updatedItem = if (existing != null) {
            existing.copy(quantity = existing.quantity + quantity)
        } else {
            CartItemEntity(cart = cart, product = product, quantity = quantity)
        }
        if (existing != null) {
            cartItemRepository.save(updatedItem)
        } else {
            cartItemRepository.save(updatedItem)
        }
        return getCart(userId)
    }

    @Transactional
    fun updateCart(userId: Long, request: UpdateCartRequest): CartDto {
        val cart = getOrCreateCart(userId)
        val item = cartItemRepository.findById(request.itemId).orElse(null)
        if (item == null || item.cart?.id != cart.id) {
            return cart.toDto()
        }
        if (request.quantity <= 0) {
            cartItemRepository.delete(item)
        } else {
            cartItemRepository.save(item.copy(quantity = request.quantity))
        }
        return getCart(userId)
    }

    @Transactional
    fun removeFromCart(userId: Long, request: RemoveFromCartRequest): CartDto {
        val cart = getOrCreateCart(userId)
        val item = cartItemRepository.findById(request.itemId).orElse(null)
        if (item != null && item.cart?.id == cart.id) {
            cartItemRepository.delete(item)
        }
        return getCart(userId)
    }

    @Transactional
    fun removeProductsFromCart(userId: Long, productIds: List<Long>) {
        if (productIds.isEmpty()) return
        val cart = getOrCreateCart(userId)
        val items = cartItemRepository.findByCartId(cart.id)
        val idsToRemove = productIds.toSet()
        val itemsToDelete = items.filter { item ->
            val productId = item.product?.id
            productId != null && idsToRemove.contains(productId)
        }
        if (itemsToDelete.isNotEmpty()) {
            cartItemRepository.deleteAll(itemsToDelete)
        }
    }

    @Transactional
    fun removeCartItemsByIds(userId: Long, cartItemIds: List<Long>) {
        if (cartItemIds.isEmpty()) return
        val cart = getOrCreateCart(userId)
        val items = cartItemRepository.findByCartId(cart.id)
        val idsToRemove = cartItemIds.toSet()
        val itemsToDelete = items.filter { idsToRemove.contains(it.id) }
        if (itemsToDelete.isNotEmpty()) {
            cartItemRepository.deleteAll(itemsToDelete)
        }
    }

    @Transactional
    fun clearCart(userId: Long): CartDto {
        val cart = getOrCreateCart(userId)
        val items = cartItemRepository.findByCartId(cart.id)
        if (items.isNotEmpty()) {
            cartItemRepository.deleteAll(items)
        }
        return cart.toDto(emptyList())
    }

    private fun CartEntity.toDto(cartItems: List<CartItemEntity> = this.items): CartDto {
        val itemsDto = cartItems.mapNotNull { it.toDto() }
        val total = itemsDto.sumOf { it.product.price * it.quantity }
        return CartDto(
            id = id,
            items = itemsDto,
            total = total
        )
    }

    private fun CartItemEntity.toDto(): CartItemDto? {
        val product = product ?: return null
        return CartItemDto(
            id = id,
            product = product.toDto(),
            quantity = quantity
        )
    }

    private fun ProductEntity.toDto() = com.example.eshop.dto.ProductDto(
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
