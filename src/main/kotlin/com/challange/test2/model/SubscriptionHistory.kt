package com.challange.test2.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "subscription_history")
class SubscriptionHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(nullable = false)
    val subscriptionId: Long,
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val fromStatus: SubscriptionStatus,
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val toStatus: SubscriptionStatus,
    
    @Column(nullable = false)
    val changedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(length = 500)
    val reason: String? = null
)
