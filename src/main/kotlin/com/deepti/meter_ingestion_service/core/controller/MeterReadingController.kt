package com.deepti.meter_ingestion_service.core.controller

import com.deepti.meter_ingestion_service.core.service.MeterReadingIngestionService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/meter-readings")
class MeterReadingController(
    private val meterReadingIngestionService: MeterReadingIngestionService
) {
    @PostMapping("/upload")
    fun uploadMeterReadings(@RequestParam("file") file: MultipartFile): ResponseEntity<String> {
        return try {
            meterReadingIngestionService.ingestMeterReadings(file)
            ResponseEntity.ok("Meter readings ingested successfully")
        } catch (ex: Exception) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to ingest readings: ${ex.message}")
        }
    }
}