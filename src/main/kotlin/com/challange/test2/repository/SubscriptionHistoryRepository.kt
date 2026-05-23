package com.challange.test2.repository

import com.challange.test2.model.SubscriptionHistory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface SubscriptionHistoryRepository : JpaRepository<SubscriptionHistory, Long> {
    
    fun findBySubscriptionIdOrderByChangedAtDesc(subscriptionId: Long): List<SubscriptionHistory>
    
    @Query("SELECT sh FROM SubscriptionHistory sh WHERE sh.subscriptionId = :subscriptionId ORDER BY sh.changedAt DESC LIMIT 1")
    fun findLastHistoryBySubscriptionId(@Param("subscriptionId") subscriptionId: Long): SubscriptionHistory?
}
