package com.example.eshop.repository

import com.example.eshop.entity.PromotionEntity
import org.springframework.data.jpa.repository.JpaRepository

interface PromotionRepository : JpaRepository<PromotionEntity, Long>
