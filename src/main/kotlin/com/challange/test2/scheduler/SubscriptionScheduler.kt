package com.challange.test2.scheduler

import com.challange.test2.service.SubscriptionService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@EnableScheduling
class SubscriptionScheduler(
    private val subscriptionService: SubscriptionService
) {
    
    private val logger = LoggerFactory.getLogger(javaClass)
    
    @Scheduled(cron = "0 0 * * * *") // Every hour at minute 0
    fun expireSubscriptions() {
        try {
            logger.info("Starting subscription expiration check...")
            subscriptionService.expireSubscriptions()
            logger.info("Subscription expiration check completed")
        } catch (e: Exception) {
            logger.error("Error during subscription expiration check", e)
        }
    }
    
    @Scheduled(cron = "0 0 9 * * *") // Every day at 9:00 AM
    fun sendReminders() {
        try {
            logger.info("Starting reminder processing...")
            val reminders = subscriptionService.getPendingReminders()
            reminders.forEach { reminder ->
                logger.info("Sending reminder to user ${reminder.userId} for subscription ${reminder.subscriptionId}")
                subscriptionService.markReminderAsSent(reminder.id)
            }
            logger.info("Reminder processing completed. Processed ${reminders.size} reminders")
        } catch (e: Exception) {
            logger.error("Error during reminder processing", e)
        }
    }
}
