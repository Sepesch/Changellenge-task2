package com.challange.test2.service

import com.fasterxml.jackson.dataformat.csv.CsvMapper
import com.fasterxml.jackson.dataformat.csv.CsvSchema
import com.challange.test2.model.Subscription
import com.challange.test2.dto.SubscriptionResponse
import com.challange.test2.dto.SubscriptionCsvRow
import org.springframework.stereotype.Service
import com.fasterxml.jackson.core.type.TypeReference

@Service
class SubscriptionExportService {

    fun exportToCsv(subscriptions: List<Subscription>): String {
        val rows = subscriptions.map { SubscriptionCsvRow.fromEntity(it) }
        return toCsvString(rows)
    }
    
    fun exportResponsesToCsv(subscriptions: List<SubscriptionResponse>): String {
        val rows = subscriptions.map { SubscriptionCsvRow.fromResponse(it) }
        return toCsvString(rows)
    }
    
    private fun toCsvString(rows: List<SubscriptionCsvRow>): String {
        val csvMapper = CsvMapper()
        val schema = CsvSchema.builder()
            .addColumn("id")
            .addColumn("userId")
            .addColumn("serviceName")
            .addColumn("status")
            .addColumn("cost")
            .addColumn("startDate")
            .addColumn("endDate")
            .addColumn("createdAt")
            .addColumn("updatedAt")
            .build()
            .withHeader()
        
        return csvMapper.writerFor(object : TypeReference<List<SubscriptionCsvRow>>() {})
            .with(schema)
            .writeValueAsString(rows)
    }
}
