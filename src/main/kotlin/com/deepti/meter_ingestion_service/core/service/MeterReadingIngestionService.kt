package com.deepti.meter_ingestion_service.core.service

import com.deepti.meter_ingestion_service.core.model.ErrorReport
import com.deepti.meter_ingestion_service.core.model.customException.InvalidNEMStructureException
import com.deepti.meter_ingestion_service.core.parser.NEMParser
import com.deepti.meter_ingestion_service.core.repository.MeterReadingRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import org.slf4j.LoggerFactory

@Service
class MeterReadingIngestionService(
    private val meterReadingRepository: MeterReadingRepository,
    private val nemParser: NEMParser

) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun ingestMeterReadings(file: MultipartFile): List<ErrorReport>? {
        val parsedResult = nemParser.parseInput(file.inputStream)
        val parsedReadings = parsedResult.first
        val errorResult = parsedResult.second
        if (parsedReadings.isNullOrEmpty() && !errorResult.isNullOrEmpty())
            throw InvalidNEMStructureException("File structure errors found", errorResult,)

        if (parsedReadings != null)
        {
            //This is to avoid trying to upload duplicate rows
            val existingReadings = meterReadingRepository.findAllByNmiInAndTimestampIn(
                parsedReadings.map { it.nmi },
                parsedReadings.map { it.timestamp })
            val newReadings = parsedReadings.filterNot { it in existingReadings }
            logger.info("Skipping ${existingReadings.count()} existingReadings")

            newReadings.chunked(SAVE_BATCH_SIZE).forEach { batch ->
                meterReadingRepository.saveAll(batch)
            }
        }
        return errorResult
    }

    companion object {
        const val SAVE_BATCH_SIZE = 500
    }
}