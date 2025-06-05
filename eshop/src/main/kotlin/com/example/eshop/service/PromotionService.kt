package com.example.eshop.service

import com.example.eshop.dto.PromoCodeRequest
import com.example.eshop.dto.PromotionDto
import com.example.eshop.repository.PromotionRepository
import org.springframework.stereotype.Service
import java.time.OffsetDateTime

@Service
class PromotionService(
    private val promotionRepository: PromotionRepository
) {
    fun listPromotions(userRole: String? = null): List<PromotionDto> =
        promotionRepository.findAll().mapNotNull { it.toDtoOrNull(userRole) }

    fun getPromotion(id: Long, userRole: String? = null): PromotionDto? =
        promotionRepository.findById(id).orElse(null)?.toDtoOrNull(userRole)

    fun getActivePromotions(userRole: String? = null): List<PromotionDto> {
        val now = OffsetDateTime.now()
        return promotionRepository.findAll()
            .filter { isActive(it, now) }
            .mapNotNull { it.toDtoOrNull(userRole) }
    }

    fun applyPromo(request: PromoCodeRequest, userRole: String? = null): PromotionDto? {
        val now = OffsetDateTime.now()
        val promo = promotionRepository.findAll()
            .firstOrNull { it.code.equals(request.code, ignoreCase = true) && isActive(it, now) }
            ?: return null
        if (!isEligibleForRole(promo.targetRoles, userRole)) return null
        return promo.toDto()
    }

    private fun isActive(entity: com.example.eshop.entity.PromotionEntity, now: OffsetDateTime): Boolean {
        val startsOk = entity.startsAt?.isBefore(now) ?: true
        val endsOk = entity.endsAt?.isAfter(now) ?: true
        return startsOk && endsOk
    }

    private fun isEligibleForRole(targetRoles: String?, userRole: String?): Boolean {
        if (targetRoles.isNullOrBlank()) return true
        if (userRole.isNullOrBlank()) return false
        val allowed = targetRoles.split(',').map { it.trim() }
        return allowed.any { it.equals(userRole, ignoreCase = true) }
    }

    private fun com.example.eshop.entity.PromotionEntity.toDto() = PromotionDto(
        id = id,
        title = title,
        description = description,
        discount = discount.toDouble(),
        code = code
    )

    private fun com.example.eshop.entity.PromotionEntity.toDtoOrNull(userRole: String?) =
        if (isEligibleForRole(targetRoles, userRole)) toDto() else null
}
