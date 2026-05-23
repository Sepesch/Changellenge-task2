package com.challange.test2.controller

import com.challange.test2.model.SubscriptionStatus
import com.challange.test2.dto.CreateSubscriptionRequest
import com.challange.test2.dto.SubscriptionResponse
import com.challange.test2.dto.SubscriptionStatistics
import com.challange.test2.dto.UpdateSubscriptionStatusRequest
import com.challange.test2.service.SubscriptionExportService
import com.challange.test2.service.SubscriptionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Subscriptions", description = "Subscription management API")
class SubscriptionController(
    private val subscriptionService: SubscriptionService,
    private val subscriptionExportService: SubscriptionExportService
) {

    @PostMapping
    @Operation(summary = "Create a new subscription")
    fun createSubscription(@RequestBody request: CreateSubscriptionRequest): ResponseEntity<SubscriptionResponse> {
        val response = subscriptionService.createSubscription(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get subscription by ID")
    fun getSubscription(@PathVariable id: Long): ResponseEntity<SubscriptionResponse> {
        val response = subscriptionService.getSubscriptionById(id)
        return ResponseEntity.ok(response)
    }

    @GetMapping
    @Operation(summary = "List all subscriptions with pagination and sorting")
    fun listSubscriptions(
        @PageableDefault(size = 20, page = 0, sort = ["createdAt"], direction = Sort.Direction.DESC) pageable: Pageable
    ): ResponseEntity<Page<SubscriptionResponse>> {
        val response = subscriptionService.listSubscriptions(pageable)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter subscriptions by various criteria")
    fun filterSubscriptions(
        @Parameter(description = "User ID")
        @RequestParam(required = false) userId: Long?,
        
        @Parameter(description = "Service name")
        @RequestParam(required = false) serviceName: String?,
        
        @Parameter(description = "Subscription status")
        @RequestParam(required = false) status: SubscriptionStatus?,
        
        @Parameter(description = "Start date from")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        startDateFrom: LocalDateTime?,
        
        @Parameter(description = "Start date to")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        startDateTo: LocalDateTime?,
        
        @Parameter(description = "End date from")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        endDateFrom: LocalDateTime?,
        
        @Parameter(description = "End date to")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        endDateTo: LocalDateTime?,
        
        @PageableDefault(size = 20, page = 0, sort = ["createdAt"], direction = Sort.Direction.DESC) pageable: Pageable
    ): ResponseEntity<Page<SubscriptionResponse>> {
        val response = subscriptionService.filterSubscriptions(
            userId, serviceName, status,
            startDateFrom, startDateTo,
            endDateFrom, endDateTo,
            pageable
        )
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update subscription status")
    fun updateSubscriptionStatus(
        @PathVariable id: Long,
        @RequestBody request: UpdateSubscriptionStatusRequest
    ): ResponseEntity<SubscriptionResponse> {
        val response = subscriptionService.updateSubscriptionStatus(id, request.status, request.reason)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{id}/pause")
    @Operation(summary = "Pause subscription")
    fun pauseSubscription(@PathVariable id: Long): ResponseEntity<SubscriptionResponse> {
        val response = subscriptionService.pauseSubscription(id)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{id}/resume")
    @Operation(summary = "Resume paused subscription")
    fun resumeSubscription(@PathVariable id: Long): ResponseEntity<SubscriptionResponse> {
        val response = subscriptionService.resumeSubscription(id)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel subscription")
    fun cancelSubscription(@PathVariable id: Long): ResponseEntity<SubscriptionResponse> {
        val response = subscriptionService.cancelSubscription(id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/user/{userId}/active")
    @Operation(summary = "Get active subscriptions for a user")
    fun getUserActiveSubscriptions(@PathVariable userId: Long): ResponseEntity<List<SubscriptionResponse>> {
        val response = subscriptionService.getActiveSubscriptionsByUser(userId)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Get subscription status change history")
    fun getSubscriptionHistory(@PathVariable id: Long): ResponseEntity<Any> {
        val history = subscriptionService.getSubscriptionHistory(id)
        return ResponseEntity.ok(history)
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get subscription statistics")
    fun getStatistics(): ResponseEntity<SubscriptionStatistics> {
        val stats = subscriptionService.getStatistics()
        return ResponseEntity.ok(stats)
    }

    @GetMapping("/export/csv")
    @Operation(summary = "Export subscriptions to CSV")
    fun exportToCsv(
        @PageableDefault(size = 1000) pageable: Pageable
    ): ResponseEntity<String> {
        val subscriptionResponses = subscriptionService.listSubscriptions(pageable).content
        val csv = subscriptionExportService.exportResponsesToCsv(subscriptionResponses)
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"subscriptions.csv\"")
            .contentType(MediaType.TEXT_PLAIN)
            .body(csv)
    }
}
