package com.deepti.meter_ingestion_service.core.service

import com.deepti.meter_ingestion_service.core.model.MeterReading
import com.deepti.meter_ingestion_service.core.parser.NEMParser
import com.deepti.meter_ingestion_service.core.repository.MeterReadingRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.springframework.mock.web.MockMultipartFile
import java.io.ByteArrayInputStream


@ExtendWith(MockitoExtension::class)
class MeterReadingIngestionServiceTest {
    @Mock
    lateinit var meterReadingRepository: MeterReadingRepository

    @Mock
    lateinit var nemParser: NEMParser

    @InjectMocks
    lateinit var meterReadingIngestionService: MeterReadingIngestionService


    @Test
    fun `SHOULD save the parsed result to database`(){
        val testInput = """
          100,NEM12,200506081149,UNITEDDP,NEMMCO
          200,NEM1201009,E1E2,1,E1,N1,01009,kWh,30,20050610
          300,20050301,0,0,0,0,0,0,0,0,0,0,0,0,0.461,0.810,0.568,1.234,1.353,1.507,1.344,1.773,0.848,1.271,0.895,1.327,1.013,1.793,0.988,0.985,0.876,0.555,0.760,0.938,0.566,0.512,0.970,0.760,0.731,0.615,0.886,0.531,0.774,0.712,0.598,0.670,0.587,0.657,0.345,0.231,A,,,20050310121004,20050310182204
        """.trimIndent()
        val inputStream = ByteArrayInputStream(testInput.toByteArray())
        val mockMultipartFile = MockMultipartFile(
            "file",
            "test.csv",
            "text/csv",
            inputStream
        )

        meterReadingIngestionService.ingestMeterReadings(mockMultipartFile)

        verify(nemParser, times(1)).parseInput(any())
        verify(meterReadingRepository, times(1)).saveAll<MeterReading>(any())

    }

}