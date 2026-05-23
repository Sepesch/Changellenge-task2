package com.challange.test2.dto

import com.challange.test2.model.SubscriptionStatus
import java.math.BigDecimal
import java.time.LocalDateTime

data class SubscriptionResponse(
    val id: Long,
    val userId: Long,
    val serviceName: String,
    val status: SubscriptionStatus,
    val cost: BigDecimal,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val pausedAt: LocalDateTime? = null,
    val cancelledAt: LocalDateTime? = null
)
