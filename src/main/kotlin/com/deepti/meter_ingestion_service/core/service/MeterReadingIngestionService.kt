package com.deepti.meter_ingestion_service.core.service

import com.deepti.meter_ingestion_service.core.parser.NEMParser
import com.deepti.meter_ingestion_service.core.repository.MeterReadingRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile


@Service
class MeterReadingIngestionService(
    private val meterReadingRepository: MeterReadingRepository,
    private val nemParser: NEMParser

) {
    @Transactional
    fun ingestMeterReadings(file: MultipartFile) {
        val parsedReadings = nemParser.parseInput(file.inputStream)
        meterReadingRepository.saveAll(parsedReadings)
    }
}