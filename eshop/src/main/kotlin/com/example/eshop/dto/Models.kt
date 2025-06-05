package com.example.eshop.dto

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.annotation.JsonNaming

// Auth
 data class LoginRequest(
    @JsonProperty("email") val email: String,
    @JsonProperty("password") val password: String
)

data class RegisterRequest(
    @JsonProperty("name") val name: String,
    @JsonProperty("email") val email: String,
    @JsonProperty("password") val password: String,
    @JsonProperty("role") val role: String
)

data class AuthResponse(
    @JsonProperty("token") val token: String,
    @JsonProperty("user") val user: UserDto
)

data class RegisterResponse(
    @JsonProperty("id") val id: Long,
    @JsonProperty("name") val name: String,
    @JsonProperty("email") val email: String,
    @JsonProperty("role") val role: String
)

// Users
 data class UserDto(
    @JsonProperty("id") val id: Long? = null,
    @JsonProperty("email") val email: String,
    @JsonProperty("first_name") val firstName: String,
    @JsonProperty("last_name") val lastName: String,
    @JsonProperty("phone") val phone: String? = null,
    @JsonProperty("role") val role: String,
    @JsonProperty("profile_image_url") val profileImageUrl: String? = null,
    @JsonProperty("is_active") val isActive: Boolean = true,
    @JsonProperty("created_at") val createdAt: String? = null,
    @JsonProperty("updated_at") val updatedAt: String? = null
)

data class UpdateProfileRequest(
    @JsonProperty("first_name") val firstName: String,
    @JsonProperty("last_name") val lastName: String,
    @JsonProperty("phone") val phone: String? = null,
    @JsonProperty("profile_image_url") val profileImageUrl: String? = null
)

data class ChangePasswordRequest(
    @JsonProperty("old_password") val oldPassword: String,
    @JsonProperty("new_password") val newPassword: String
)

data class UploadImageResponse(
    @JsonProperty("image_url") val imageUrl: String
)

data class UserRegistrationRequest(
    @JsonProperty("email") val email: String,
    @JsonProperty("name") val name: String,
    @JsonProperty("first_name") val firstName: String? = null,
    @JsonProperty("last_name") val lastName: String? = null,
    @JsonProperty("phone") val phone: String? = null,
    @JsonProperty("role") val role: String,
    @JsonProperty("profile_image_url") val profileImageUrl: String? = null
)

data class UserRegistrationWithRoleRequest(
    @JsonProperty("email") val email: String,
    @JsonProperty("name") val name: String,
    @JsonProperty("first_name") val firstName: String? = null,
    @JsonProperty("last_name") val lastName: String? = null,
    @JsonProperty("phone") val phone: String? = null,
    @JsonProperty("role") val role: String
)

data class FlexibleRegistrationRequest(
    @JsonProperty("email") val email: String? = null,
    @JsonProperty("name") val name: String? = null,
    @JsonProperty("first_name") val firstName: String? = null,
    @JsonProperty("last_name") val lastName: String? = null,
    @JsonProperty("phone") val phone: String? = null,
    @JsonProperty("role") val role: String? = null,
    @JsonProperty("profile_image_url") val profileImageUrl: String? = null
)

// Products & Stores
data class ProductDto(
    @JsonProperty("id") val id: Long? = null,
    @JsonProperty("name") val name: String,
    @JsonProperty("description") val description: String,
    @JsonProperty("price") val price: Double,
    @JsonProperty("imageUrl") val imageUrl: String? = null,
    @JsonProperty("category") val category: String,
    @JsonProperty("stockQuantity") val stockQuantity: Int,
    @JsonProperty("storeId") val storeId: Long,
    @JsonProperty("isActive") val isActive: Boolean = true,
    @JsonProperty("createdAt") val createdAt: String? = null,
    @JsonProperty("storeRating") val storeRating: Double? = null,
    @JsonProperty("distanceKm") val distanceKm: Double? = null,
    @JsonProperty("preferred") val preferred: Boolean? = null
)

data class StoreDto(
    @JsonProperty("id") val id: Long? = null,
    @JsonProperty("name") val name: String,
    @JsonProperty("description") val description: String? = null,
    @JsonProperty("ownerId") val ownerId: Long,
    @JsonProperty("category") val category: String,
    @JsonProperty("address") val address: String,
    @JsonProperty("latitude") val latitude: Double? = null,
    @JsonProperty("longitude") val longitude: Double? = null,
    @JsonProperty("phone") val phone: String,
    @JsonProperty("email") val email: String? = null,
    @JsonProperty("imageUrl") val imageUrl: String? = null,
    @JsonProperty("rating") val rating: Double? = null,
    @JsonProperty("isActive") val isActive: Boolean = true,
    @JsonProperty("openingTime") val openingTime: String? = null,
    @JsonProperty("closingTime") val closingTime: String? = null,
    @JsonProperty("deliveryFee") val deliveryFee: Double? = null,
    @JsonProperty("minimumOrder") val minimumOrder: Double? = null,
    @JsonProperty("createdAt") val createdAt: String? = null,
    @JsonProperty("distanceKm") val distanceKm: Double? = null
)

// Orders
data class OrderDto(
    @JsonProperty("id") val id: Long? = null,
    @JsonProperty("customerId") val customerId: Long,
    @JsonProperty("storeId") val storeId: Long,
    @JsonProperty("driverId") val driverId: Long? = null,
    @JsonProperty("orderItems") val orderItems: List<OrderItemDto>,
    @JsonProperty("totalAmount") val totalAmount: Double,
    @JsonProperty("status") val status: String,
    @JsonProperty("fulfillmentStatus") val fulfillmentStatus: String? = null,
    @JsonProperty("deliveryAddress") val deliveryAddress: String,
    @JsonProperty("createdAt") val createdAt: String? = null,
    @JsonProperty("deliveredAt") val deliveredAt: String? = null,
    @JsonProperty("pickupReadyAt") val pickupReadyAt: String? = null,
    @JsonProperty("rejectedReason") val rejectedReason: String? = null
)

data class OrderItemDto(
    @JsonProperty("id") val id: Long? = null,
    @JsonProperty("productId") val productId: Long,
    @JsonProperty("quantity") val quantity: Int,
    @JsonProperty("price") val price: Double,
    @JsonProperty("product") val product: ProductDto? = null
)

// Cart
 data class CartDto(
    @JsonProperty("id") val id: Long,
    @JsonProperty("items") val items: List<CartItemDto>,
    @JsonProperty("total") val total: Double
)

data class CartItemDto(
    @JsonProperty("id") val id: Long,
    @JsonProperty("product") val product: ProductDto,
    @JsonProperty("quantity") val quantity: Int
)

data class AddToCartRequest(
    @JsonProperty("productId") val productId: Long,
    @JsonProperty("quantity") val quantity: Int,
    @JsonProperty("userId") val userId: Long
)

data class UpdateCartRequest(
    @JsonProperty("itemId") val itemId: Long,
    @JsonProperty("quantity") val quantity: Int,
    @JsonProperty("userId") val userId: Long
)

data class RemoveFromCartRequest(
    @JsonProperty("itemId") val itemId: Long,
    @JsonProperty("userId") val userId: Long
)

// Orders - requests
data class CreateOrderRequest(
    @JsonProperty("deliveryAddress") val deliveryAddress: String,
    @JsonProperty("paymentMethod") val paymentMethod: String,
    @JsonProperty("items") val items: List<OrderItemRequest>,
    @JsonProperty("notes") val notes: String? = null,
    // Optional cart item IDs to precisely clear only what was ordered
    @JsonProperty("cartItemIds") val cartItemIds: List<Long>? = null
)

data class OrderItemRequest(
    @JsonProperty("productId") val productId: Long,
    @JsonProperty("quantity") val quantity: Int,
    @JsonProperty("cartItemId") val cartItemId: Long? = null
)

data class UpdateOrderStatusRequest(
    @JsonProperty("status") val status: String
)

data class AcceptOrderRequest(
    @JsonProperty("accepted") val accepted: Boolean = true
)

data class OrderBatchResponse(
    @JsonProperty("orders") val orders: List<OrderDto>
)

// Reviews
 data class ReviewDto(
    @JsonProperty("id") val id: Long? = null,
    @JsonProperty("storeId") val storeId: Long,
    @JsonProperty("userId") val userId: Long? = null,
    @JsonProperty("user") val user: UserDto? = null,
    @JsonProperty("rating") val rating: Int,
    @JsonProperty("comment") val comment: String
)

data class CreateReviewRequest(
    @JsonProperty("storeId") val storeId: Long,
    @JsonProperty("rating") val rating: Int,
    @JsonProperty("comment") val comment: String
)

// Notifications & promotions
 @JsonNaming(PropertyNamingStrategies.LowerCamelCaseStrategy::class)
 data class NotificationPayload(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val type: String,
    val referenceId: String? = null,
    val expiresAt: Long? = null
)

data class NotificationCreateRequest(
    val userId: Long? = null,
    val title: String,
    val message: String,
    val type: String? = null,
    val referenceId: String? = null,
    val expiresAt: Long? = null,
    val targetRole: String? = null
)

data class PromotionDto(
    @JsonProperty("id") val id: Long,
    @JsonProperty("title") val title: String,
    @JsonProperty("description") val description: String,
    @JsonProperty("discount") val discount: Double,
    @JsonProperty("code") val code: String? = null
)

data class PromoCodeRequest(
    @JsonProperty("code") val code: String
)

data class ImageUploadResponse(
    @JsonProperty("imageUrl") val imageUrl: String
)

data class DriverStatsDto(
    @JsonProperty("completedOrders") val completedOrders: Int,
    @JsonProperty("earnings") val earnings: Double
)

data class SearchProductsResponse(
    @JsonProperty("products") val products: List<ProductDto>
)

// Misc
 data class MarkNotificationReadRequest(
    @JsonProperty("read") val read: Boolean = true
)
