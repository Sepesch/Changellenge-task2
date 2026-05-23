package com.challange.test2.repository

import com.challange.test2.model.Subscription
import com.challange.test2.model.SubscriptionStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface SubscriptionRepository : JpaRepository<Subscription, Long> {
    
    fun findByUserId(userId: Long, pageable: Pageable): Page<Subscription>
    
    fun findByUserIdAndStatus(userId: Long, status: SubscriptionStatus, pageable: Pageable): Page<Subscription>
    
    fun findByStatus(status: SubscriptionStatus, pageable: Pageable): Page<Subscription>
    
    fun findByServiceName(serviceName: String, pageable: Pageable): Page<Subscription>
    
    @Query("""
        SELECT s FROM Subscription s 
        WHERE (:userId IS NULL OR s.userId = :userId)
        AND (:serviceName IS NULL OR s.serviceName = :serviceName)
        AND (:status IS NULL OR s.status = :status)
        AND (:startDateFrom IS NULL OR s.startDate >= :startDateFrom)
        AND (:startDateTo IS NULL OR s.startDate <= :startDateTo)
        AND (:endDateFrom IS NULL OR s.endDate >= :endDateFrom)
        AND (:endDateTo IS NULL OR s.endDate <= :endDateTo)
    """)
    fun findWithFilters(
        @Param("userId") userId: Long?,
        @Param("serviceName") serviceName: String?,
        @Param("status") status: SubscriptionStatus?,
        @Param("startDateFrom") startDateFrom: LocalDateTime?,
        @Param("startDateTo") startDateTo: LocalDateTime?,
        @Param("endDateFrom") endDateFrom: LocalDateTime?,
        @Param("endDateTo") endDateTo: LocalDateTime?,
        pageable: Pageable
    ): Page<Subscription>
    
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.status = :status")
    fun countByStatus(@Param("status") status: SubscriptionStatus): Long
    
    @Query("SELECT s FROM Subscription s WHERE s.status = :status AND s.endDate <= :now")
    fun findExpiredSubscriptions(
        @Param("status") status: SubscriptionStatus,
        @Param("now") now: LocalDateTime
    ): List<Subscription>
    
    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId AND s.status = :status")
    fun findActiveSubscriptionsByUser(
        @Param("userId") userId: Long,
        @Param("status") status: SubscriptionStatus
    ): List<Subscription>
}
