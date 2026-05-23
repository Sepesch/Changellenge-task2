package com.challange.test2.dto

import com.challange.test2.model.Subscription

data class SubscriptionCsvRow(
    val id: Long,
    val userId: Long,
    val serviceName: String,
    val status: String,
    val cost: String,
    val startDate: String,
    val endDate: String,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromEntity(subscription: Subscription): SubscriptionCsvRow {
            return SubscriptionCsvRow(
                id = subscription.id,
                userId = subscription.userId,
                serviceName = subscription.serviceName,
                status = subscription.status.toString(),
                cost = subscription.cost.toString(),
                startDate = subscription.startDate.toString(),
                endDate = subscription.endDate.toString(),
                createdAt = subscription.createdAt.toString(),
                updatedAt = subscription.updatedAt.toString()
            )
        }
        
        fun fromResponse(response: SubscriptionResponse): SubscriptionCsvRow {
            return SubscriptionCsvRow(
                id = response.id,
                userId = response.userId,
                serviceName = response.serviceName,
                status = response.status.toString(),
                cost = response.cost.toString(),
                startDate = response.startDate.toString(),
                endDate = response.endDate.toString(),
                createdAt = response.createdAt.toString(),
                updatedAt = response.updatedAt.toString()
            )
        }
    }
}
