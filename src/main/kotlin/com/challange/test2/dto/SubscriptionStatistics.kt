package com.challange.test2.dto

data class SubscriptionStatistics(
    val totalCount: Long,
    val activeCount: Long,
    val pausedCount: Long,
    val cancelledCount: Long,
    val expiredCount: Long
)
