package com.challange.test2.repository

import com.challange.test2.model.SubscriptionReminder
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface SubscriptionReminderRepository : JpaRepository<SubscriptionReminder, Long> {
    
    @Query("SELECT sr FROM SubscriptionReminder sr WHERE sr.sent = false AND sr.reminderDate <= :now")
    fun findPendingReminders(@Param("now") now: LocalDateTime): List<SubscriptionReminder>
    
    fun findBySubscriptionIdAndSent(subscriptionId: Long, sent: Boolean): List<SubscriptionReminder>
}
