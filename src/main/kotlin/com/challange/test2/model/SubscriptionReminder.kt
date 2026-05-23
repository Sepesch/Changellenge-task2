package com.challange.test2.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "subscription_reminders")
class SubscriptionReminder(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(nullable = false)
    val subscriptionId: Long,
    
    @Column(nullable = false)
    val userId: Long,
    
    @Column(nullable = false)
    val reminderDate: LocalDateTime,
    
    @Column(nullable = false)
    var sent: Boolean = false,
    
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
