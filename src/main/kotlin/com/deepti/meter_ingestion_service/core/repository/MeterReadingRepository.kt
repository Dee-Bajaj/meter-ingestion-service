package com.deepti.meter_ingestion_service.core.repository

import com.deepti.meter_ingestion_service.core.model.MeterReading
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime
import java.util.UUID

interface MeterReadingRepository : JpaRepository<MeterReading, UUID> {
    fun findAllByNmiInAndTimestampIn(nmis: List<String>, timestamps: List<LocalDateTime>): List<MeterReading>
}