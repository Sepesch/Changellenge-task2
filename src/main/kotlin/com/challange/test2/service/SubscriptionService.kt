package com.challange.test2.service

import com.challange.test2.model.*
import com.challange.test2.dto.CreateSubscriptionRequest
import com.challange.test2.dto.SubscriptionResponse
import com.challange.test2.dto.SubscriptionStatistics
import com.challange.test2.repository.SubscriptionHistoryRepository
import com.challange.test2.repository.SubscriptionReminderRepository
import com.challange.test2.repository.SubscriptionRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Service
@Transactional
class SubscriptionService(
    private val subscriptionRepository: SubscriptionRepository,
    private val subscriptionHistoryRepository: SubscriptionHistoryRepository,
    private val subscriptionReminderRepository: SubscriptionReminderRepository
) {

    fun createSubscription(request: CreateSubscriptionRequest): SubscriptionResponse {
        validateDates(request.startDate, request.endDate)
        validateCost(request.cost)
        
        val subscription = Subscription(
            userId = request.userId,
            serviceName = request.serviceName,
            status = SubscriptionStatus.ACTIVE,
            cost = request.cost,
            startDate = request.startDate,
            endDate = request.endDate
        )
        
        val saved = subscriptionRepository.save(subscription)
        
        // Create history record
        subscriptionHistoryRepository.save(
            SubscriptionHistory(
                subscriptionId = saved.id,
                fromStatus = SubscriptionStatus.ACTIVE,
                toStatus = SubscriptionStatus.ACTIVE,
                reason = "Subscription created"
            )
        )
        
        // Create reminder for 7 days before expiration
        createReminder(saved.id, saved.userId, saved.endDate.minusDays(7))
        
        return toResponse(saved)
    }

    fun getSubscriptionById(id: Long): SubscriptionResponse {
        val subscription = subscriptionRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Subscription not found with id: $id") }
        return toResponse(subscription)
    }

    fun listSubscriptions(pageable: Pageable): Page<SubscriptionResponse> {
        return subscriptionRepository.findAll(pageable).map { toResponse(it) }
    }

    fun filterSubscriptions(
        userId: Long?,
        serviceName: String?,
        status: SubscriptionStatus?,
        startDateFrom: LocalDateTime?,
        startDateTo: LocalDateTime?,
        endDateFrom: LocalDateTime?,
        endDateTo: LocalDateTime?,
        pageable: Pageable
    ): Page<SubscriptionResponse> {
        return subscriptionRepository.findWithFilters(
            userId, serviceName, status,
            startDateFrom, startDateTo,
            endDateFrom, endDateTo,
            pageable
        ).map { toResponse(it) }
    }

    fun updateSubscriptionStatus(
        id: Long,
        newStatus: SubscriptionStatus,
        reason: String? = null
    ): SubscriptionResponse {
        val subscription = subscriptionRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Subscription not found with id: $id") }
        
        validateStatusTransition(subscription.status, newStatus)
        
        val oldStatus = subscription.status
        subscription.status = newStatus
        
        when (newStatus) {
            SubscriptionStatus.PAUSED -> subscription.pausedAt = LocalDateTime.now()
            SubscriptionStatus.CANCELLED -> subscription.cancelledAt = LocalDateTime.now()
            else -> {}
        }
        
        val updated = subscriptionRepository.save(subscription)
        
        // Save history
        subscriptionHistoryRepository.save(
            SubscriptionHistory(
                subscriptionId = id,
                fromStatus = oldStatus,
                toStatus = newStatus,
                reason = reason
            )
        )
        
        return toResponse(updated)
    }

    fun pauseSubscription(id: Long): SubscriptionResponse {
        return updateSubscriptionStatus(id, SubscriptionStatus.PAUSED, "Subscription paused")
    }

    fun cancelSubscription(id: Long): SubscriptionResponse {
        return updateSubscriptionStatus(id, SubscriptionStatus.CANCELLED, "Subscription cancelled")
    }

    fun resumeSubscription(id: Long): SubscriptionResponse {
        val subscription = subscriptionRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Subscription not found with id: $id") }
        
        if (subscription.status != SubscriptionStatus.PAUSED) {
            throw IllegalArgumentException("Can only resume paused subscriptions")
        }
        
        subscription.status = SubscriptionStatus.ACTIVE
        subscription.pausedAt = null
        val updated = subscriptionRepository.save(subscription)
        
        subscriptionHistoryRepository.save(
            SubscriptionHistory(
                subscriptionId = id,
                fromStatus = SubscriptionStatus.PAUSED,
                toStatus = SubscriptionStatus.ACTIVE,
                reason = "Subscription resumed"
            )
        )
        
        return toResponse(updated)
    }

    fun getActiveSubscriptionsByUser(userId: Long): List<SubscriptionResponse> {
        return subscriptionRepository.findActiveSubscriptionsByUser(userId, SubscriptionStatus.ACTIVE)
            .map { toResponse(it) }
    }

    fun getSubscriptionHistory(subscriptionId: Long): List<SubscriptionHistory> {
        return subscriptionHistoryRepository.findBySubscriptionIdOrderByChangedAtDesc(subscriptionId)
    }

    fun getStatistics(): SubscriptionStatistics {
        return SubscriptionStatistics(
            totalCount = subscriptionRepository.count(),
            activeCount = subscriptionRepository.countByStatus(SubscriptionStatus.ACTIVE),
            pausedCount = subscriptionRepository.countByStatus(SubscriptionStatus.PAUSED),
            cancelledCount = subscriptionRepository.countByStatus(SubscriptionStatus.CANCELLED),
            expiredCount = subscriptionRepository.countByStatus(SubscriptionStatus.EXPIRED)
        )
    }

    fun expireSubscriptions() {
        val now = LocalDateTime.now()
        val expiredSubscriptions = subscriptionRepository.findExpiredSubscriptions(
            SubscriptionStatus.ACTIVE,
            now
        )
        
        expiredSubscriptions.forEach { subscription ->
            subscription.status = SubscriptionStatus.EXPIRED
            subscriptionRepository.save(subscription)
            
            subscriptionHistoryRepository.save(
                SubscriptionHistory(
                    subscriptionId = subscription.id,
                    fromStatus = SubscriptionStatus.ACTIVE,
                    toStatus = SubscriptionStatus.EXPIRED,
                    reason = "Subscription expired"
                )
            )
        }
    }

    fun createReminder(subscriptionId: Long, userId: Long, reminderDate: LocalDateTime) {
        subscriptionReminderRepository.save(
            SubscriptionReminder(
                subscriptionId = subscriptionId,
                userId = userId,
                reminderDate = reminderDate
            )
        )
    }

    fun getPendingReminders(): List<SubscriptionReminder> {
        return subscriptionReminderRepository.findPendingReminders(LocalDateTime.now())
    }

    fun markReminderAsSent(id: Long) {
        val reminder = subscriptionReminderRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Reminder not found") }
        reminder.sent = true
        subscriptionReminderRepository.save(reminder)
    }

    private fun validateDates(startDate: LocalDateTime, endDate: LocalDateTime) {
        if (!endDate.isAfter(startDate)) {
            throw IllegalArgumentException("End date must be after start date")
        }
        if (startDate.isBefore(LocalDateTime.now())) {
            throw IllegalArgumentException("Start date cannot be in the past")
        }
    }

    private fun validateCost(cost: java.math.BigDecimal) {
        if (cost.signum() <= 0) {
            throw IllegalArgumentException("Cost must be greater than 0")
        }
    }

    private fun validateStatusTransition(currentStatus: SubscriptionStatus, newStatus: SubscriptionStatus) {
        val validTransitions = mapOf(
            SubscriptionStatus.ACTIVE to listOf(SubscriptionStatus.PAUSED, SubscriptionStatus.CANCELLED),
            SubscriptionStatus.PAUSED to listOf(SubscriptionStatus.ACTIVE, SubscriptionStatus.CANCELLED),
            SubscriptionStatus.CANCELLED to emptyList(),
            SubscriptionStatus.EXPIRED to emptyList()
        )
        
        val allowedTransitions = validTransitions[currentStatus] ?: emptyList()
        if (!allowedTransitions.contains(newStatus)) {
            throw IllegalArgumentException("Cannot transition from $currentStatus to $newStatus")
        }
    }

    private fun toResponse(subscription: Subscription): SubscriptionResponse {
        return SubscriptionResponse(
            id = subscription.id,
            userId = subscription.userId,
            serviceName = subscription.serviceName,
            status = subscription.status,
            cost = subscription.cost,
            startDate = subscription.startDate,
            endDate = subscription.endDate,
            createdAt = subscription.createdAt,
            updatedAt = subscription.updatedAt,
            pausedAt = subscription.pausedAt,
            cancelledAt = subscription.cancelledAt
        )
    }
}
