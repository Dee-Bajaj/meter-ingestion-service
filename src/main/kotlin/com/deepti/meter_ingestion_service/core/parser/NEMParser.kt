package com.deepti.meter_ingestion_service.core.parser

import com.deepti.meter_ingestion_service.core.model.MeterReading
import org.springframework.stereotype.Component
import java.io.InputStream
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Component
class NEMParser {
    fun parseInput(inputStream: InputStream): List<MeterReading> {
        lateinit var currentNmi: String
        lateinit var intervalLength: String
        var numOfReadings: Int? = null
        val meterReadings = mutableListOf<MeterReading>()

        inputStream.bufferedReader().useLines { lines ->
            lines.forEach { line ->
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
            }
        }
        return meterReadings
    }

    private fun getNumberOfReadingsForGivenInterval(intervalLength: Int): Int {
        return (HOURS_IN_DAY * MINS_IN_HOUR) / intervalLength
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