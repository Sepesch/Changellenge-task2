package com.challange.test2.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class CreateSubscriptionRequest(
    val userId: Long,
    val serviceName: String,
    val cost: BigDecimal,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime
)
