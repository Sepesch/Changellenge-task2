package com.challange.test2.service

import com.challange.test2.model.Subscription
import com.challange.test2.model.SubscriptionStatus
import com.challange.test2.dto.CreateSubscriptionRequest
import com.challange.test2.repository.SubscriptionHistoryRepository
import com.challange.test2.repository.SubscriptionReminderRepository
import com.challange.test2.repository.SubscriptionRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import java.math.BigDecimal
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@SpringBootTest
@ActiveProfiles("test")
class SubscriptionServiceTest {

    @Autowired
    private lateinit var subscriptionService: SubscriptionService

    @Autowired
    private lateinit var subscriptionRepository: SubscriptionRepository

    @Test
    fun `should create subscription successfully`() {
        val request = CreateSubscriptionRequest(
            userId = 1L,
            serviceName = "Premium",
            cost = BigDecimal("29.99"),
            startDate = LocalDateTime.now().plusDays(1),
            endDate = LocalDateTime.now().plusDays(31)
        )
        
        val response = subscriptionService.createSubscription(request)
        
        assertNotNull(response.id)
        assertEquals(SubscriptionStatus.ACTIVE, response.status)
        assertEquals(request.serviceName, response.serviceName)
        assertEquals(1L, response.userId)
    }

    @Test
    fun `should throw exception when end date is before start date`() {
        val request = CreateSubscriptionRequest(
            userId = 1L,
            serviceName = "Premium",
            cost = BigDecimal("29.99"),
            startDate = LocalDateTime.now().plusDays(30),
            endDate = LocalDateTime.now().plusDays(1)
        )
        
        assertThrows<IllegalArgumentException> {
            subscriptionService.createSubscription(request)
        }
    }

    @Test
    fun `should throw exception when cost is negative`() {
        val request = CreateSubscriptionRequest(
            userId = 1L,
            serviceName = "Premium",
            cost = BigDecimal("-10"),
            startDate = LocalDateTime.now().plusDays(1),
            endDate = LocalDateTime.now().plusDays(31)
        )
        
        assertThrows<IllegalArgumentException> {
            subscriptionService.createSubscription(request)
        }
    }

    @Test
    fun `should pause subscription successfully`() {
        val request = CreateSubscriptionRequest(
            userId = 2L,
            serviceName = "Standard",
            cost = BigDecimal("19.99"),
            startDate = LocalDateTime.now().plusDays(1),
            endDate = LocalDateTime.now().plusDays(31)
        )
        
        val created = subscriptionService.createSubscription(request)
        val paused = subscriptionService.pauseSubscription(created.id)
        
        assertEquals(SubscriptionStatus.PAUSED, paused.status)
        assertNotNull(paused.pausedAt)
    }

    @Test
    fun `should resume paused subscription`() {
        val request = CreateSubscriptionRequest(
            userId = 3L,
            serviceName = "Basic",
            cost = BigDecimal("9.99"),
            startDate = LocalDateTime.now().plusDays(1),
            endDate = LocalDateTime.now().plusDays(31)
        )
        
        val created = subscriptionService.createSubscription(request)
        val paused = subscriptionService.pauseSubscription(created.id)
        val resumed = subscriptionService.resumeSubscription(paused.id)
        
        assertEquals(SubscriptionStatus.ACTIVE, resumed.status)
    }

    @Test
    fun `should get statistics successfully`() {
        val stats = subscriptionService.getStatistics()
        
        assertNotNull(stats.totalCount)
        assertNotNull(stats.activeCount)
        assertNotNull(stats.pausedCount)
    }

    @Test
    fun `should throw exception when subscription not found`() {
        assertThrows<IllegalArgumentException> {
            subscriptionService.getSubscriptionById(999999L)
        }
    }
}
