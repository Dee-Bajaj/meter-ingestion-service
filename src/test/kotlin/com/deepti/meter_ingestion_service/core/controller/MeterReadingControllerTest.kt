package com.deepti.meter_ingestion_service.core.controller

import com.deepti.meter_ingestion_service.core.model.ErrorReport
import com.deepti.meter_ingestion_service.core.model.customException.InvalidNEMStructureException
import com.deepti.meter_ingestion_service.core.service.MeterReadingIngestionService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.whenever
import org.springframework.http.HttpStatus
import org.springframework.mock.web.MockMultipartFile
import java.io.ByteArrayInputStream


@ExtendWith(MockitoExtension::class)
class MeterReadingControllerTest {

    @Mock
    private lateinit var meterReadingIngestionService: MeterReadingIngestionService

    @InjectMocks
    lateinit var meterReadingController: MeterReadingController

    @Test
    fun `SHOULD return 200 WHEN there are no error rows`() {
        val inputStream = ByteArrayInputStream("testInput".toByteArray())
        val mockMultipartFile = MockMultipartFile(
            "file",
            "test.csv",
            "text/csv",
            inputStream
        )
        whenever(meterReadingIngestionService.ingestMeterReadings(any())).doReturn(null)

        val result = meterReadingController.uploadMeterReadings(mockMultipartFile)

        assertThat(result.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    fun `SHOULD return 206 WHEN ingestion is partially successful`() {
        val inputStream = ByteArrayInputStream("testInput".toByteArray())
        val mockMultipartFile = MockMultipartFile(
            "file",
            "test.csv",
            "text/csv",
            inputStream
        )
        val errorReport = listOf(ErrorReport("123", "300,0,0", "error occured"))
        whenever(meterReadingIngestionService.ingestMeterReadings(any())).doReturn(errorReport)

        val result = meterReadingController.uploadMeterReadings(mockMultipartFile)

        assertThat(result.statusCode).isEqualTo(HttpStatus.PARTIAL_CONTENT)
    }

    @Test
    fun `SHOULD return 422 WHEN file has structure errors`() {
        val inputStream = ByteArrayInputStream("testInput".toByteArray())
        val mockMultipartFile = MockMultipartFile(
            "file",
            "test.csv",
            "text/csv",
            inputStream
        )
        val errorReport = listOf(ErrorReport("123", "300,0,0", "error occured"))
        whenever(meterReadingIngestionService.ingestMeterReadings(any()))
            .doThrow(InvalidNEMStructureException("invalid NEM structure", errorReport))

        val result = meterReadingController.uploadMeterReadings(mockMultipartFile)

        assertThat(result.statusCode).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY)
    }
}