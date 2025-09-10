package com.deepti.meter_ingestion_service.core.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "meter_readings")
data class MeterReading(
    @Id
    @GeneratedValue
    val id: UUID? = null,

    @Column
    val nmi: String,

    @Column(name = "\"timestamp\"")
    val timestamp: LocalDateTime,

    @Column
    val consumption: BigDecimal
)
