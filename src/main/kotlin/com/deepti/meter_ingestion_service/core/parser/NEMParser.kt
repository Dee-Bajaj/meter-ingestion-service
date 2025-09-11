package com.deepti.meter_ingestion_service.core.parser

import com.deepti.meter_ingestion_service.core.model.ErrorReport
import com.deepti.meter_ingestion_service.core.model.MeterReading
import com.deepti.meter_ingestion_service.core.validator.NEMStructureValidator
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.io.InputStream
import java.lang.Exception
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Component
class NEMParser(
    private val nemStructureValidator: NEMStructureValidator
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun parseInput(inputStream: InputStream): Pair<List<MeterReading>?, List<ErrorReport>?> {
        lateinit var currentNmi: String
        lateinit var intervalLength: String
        var numOfReadings: Int? = null
        val meterReadings = mutableListOf<MeterReading>()
        val failedRows = mutableListOf<ErrorReport>()

        inputStream.bufferedReader().useLines { lines ->
            val lineList = lines.toList()
            val processedLines = preprocessLines(lineList)
            val errors = nemStructureValidator.validateStructure(processedLines)
            if(errors.isNotEmpty())
                return Pair(null,errors)

            processedLines.forEach { line ->
                try {
                    when {
                        line.startsWith(NMI_DATA_PREFIX) -> {
                            val parts = line.split(LINE_SPLIT_DELIMITER)
                            currentNmi = parts[1]
                            intervalLength = parts[8]
                            numOfReadings = getNumberOfReadingsForGivenInterval(intervalLength.toInt())
                        }

                        line.startsWith(INTERVAL_DATA_PREFIX) && currentNmi != null -> {
                            val parts = line.split(LINE_SPLIT_DELIMITER)
                            val dateStr = parts[1]
                            val date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(DATE_FORMAT))

                            val values = parts.drop(2).take(numOfReadings!!)

                            values.forEachIndexed { index, value ->
                                if (value.isNotBlank() && value.isNotEmpty()) {
                                    val timestamp = date.atTime(LocalTime.MIDNIGHT)
                                        .plusMinutes((index * intervalLength.toInt()).toLong())
                                    val reading = MeterReading(
                                        nmi = currentNmi,
                                        timestamp = timestamp,
                                        consumption = value.toBigDecimalOrNull() ?: BigDecimal.ZERO
                                    )
                                    meterReadings.add(reading)
                                }
                            }
                        }
                    }
                } catch (ex: Exception) {
                    logger.error("Error occurred for current nmi value $currentNmi")
                    failedRows.add(ErrorReport(currentNmi, line.take(50), ex.message!!))
                }
            }
        }
        return Pair(meterReadings, if (failedRows.isNotEmpty()) failedRows else null)
    }

    private fun getNumberOfReadingsForGivenInterval(intervalLength: Int): Int {
        return (HOURS_IN_DAY * MINS_IN_HOUR) / intervalLength
    }
    fun preprocessLines(lines: List<String>): List<String> {
        val result = mutableListOf<String>()
        val buffer = StringBuilder()

        for (line in lines) {
            val trimmed = line.trim()

            if (trimmed.startsWith("100") || trimmed.startsWith(NMI_DATA_PREFIX) || trimmed.startsWith(INTERVAL_DATA_PREFIX) || trimmed.startsWith("400") || trimmed.startsWith("500")  || trimmed.startsWith("900")) {
                if (buffer.isNotEmpty()) {
                    result.add(buffer.toString())
                    buffer.clear()
                }
                buffer.append(trimmed)
            } else {
                buffer.append(trimmed)
            }
        }

        if (buffer.isNotEmpty()) {
            result.add(buffer.toString())
        }

        return result
    }


    companion object {
        const val LINE_SPLIT_DELIMITER = ","
        const val NMI_DATA_PREFIX = "200"
        const val INTERVAL_DATA_PREFIX = "300"
        const val DATE_FORMAT = "yyyyMMdd"
        const val HOURS_IN_DAY = 24
        const val MINS_IN_HOUR = 60
    }
}