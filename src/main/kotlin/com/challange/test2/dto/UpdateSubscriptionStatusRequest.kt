package com.challange.test2.dto

import com.challange.test2.model.SubscriptionStatus

data class UpdateSubscriptionStatusRequest(
    val status: SubscriptionStatus,
    val reason: String? = null
)
