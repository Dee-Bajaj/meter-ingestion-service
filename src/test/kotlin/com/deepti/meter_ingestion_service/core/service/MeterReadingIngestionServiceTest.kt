package com.deepti.meter_ingestion_service.core.service

import com.deepti.meter_ingestion_service.core.model.ErrorReport
import com.deepti.meter_ingestion_service.core.model.MeterReading
import com.deepti.meter_ingestion_service.core.model.customException.InvalidNEMStructureException
import com.deepti.meter_ingestion_service.core.parser.NEMParser
import com.deepti.meter_ingestion_service.core.repository.MeterReadingRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.mock.web.MockMultipartFile
import java.io.ByteArrayInputStream
import java.math.BigDecimal
import java.time.LocalDateTime


@ExtendWith(MockitoExtension::class)
class MeterReadingIngestionServiceTest {
    @Mock
    lateinit var meterReadingRepository: MeterReadingRepository

    @Mock
    lateinit var nemParser: NEMParser

    @InjectMocks
    lateinit var meterReadingIngestionService: MeterReadingIngestionService


    @Test
    fun `SHOULD save the parsed result to database`() {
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
        val uuid = java.util.UUID.randomUUID()
        val meterReadings = listOf(MeterReading(uuid, "NEM1201009", LocalDateTime.now(), 1.toBigDecimal()))
        whenever(nemParser.parseInput(any()))
            .doReturn(Pair(meterReadings, null))

        meterReadingIngestionService.ingestMeterReadings(mockMultipartFile)

        verify(nemParser, times(1)).parseInput(any())
        verify(meterReadingRepository, times(1)).saveAll<MeterReading>(any())

    }

    @Test
    fun `SHOULD return the failed rows WHEN present`() {
        val uuid = java.util.UUID.randomUUID()
        val meterReadings = listOf(MeterReading(uuid, "NEM1201009", LocalDateTime.now(), 1.toBigDecimal()))
        val errors = listOf(ErrorReport("NEM1201009", "300,20050301,0,0,0,0,0", "error msg"))
        whenever(nemParser.parseInput(any()))
            .doReturn(Pair(meterReadings, errors))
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

        val result = meterReadingIngestionService.ingestMeterReadings(mockMultipartFile)

        assertThat(result).isNotNull
        assertThat(result?.first()?.errorMsg).isEqualTo("error msg")
    }

    @Test
    fun `SHOULD save readings in batches of 500`() {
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
        val fakeMassReadings = (1..1200).map {
            MeterReading(
                nmi = "NMI$it",
                timestamp = LocalDateTime.now().plusMinutes(it.toLong()),
                consumption = BigDecimal.valueOf(it.toDouble())
            )
        }
        whenever(nemParser.parseInput(any()))
            .doReturn(Pair(fakeMassReadings, null))

        meterReadingIngestionService.ingestMeterReadings(mockMultipartFile)

        verify(meterReadingRepository, times(3)).saveAll<MeterReading>(any())
    }

    @Test
    fun `SHOULD only save new meter readings`() {
        val nmi = "NEM100"
        val timestamp1 = LocalDateTime.of(2025, 1, 1, 0, 0)
        val timestamp2 = LocalDateTime.of(2025, 1, 1, 0, 30)

        val parsedReadings = listOf(
            MeterReading(nmi = nmi, timestamp = timestamp1, consumption = BigDecimal("1.1")),
            MeterReading(nmi = nmi, timestamp = timestamp2, consumption = BigDecimal("2.2"))
        )

        val existingReadings = listOf(
            MeterReading(nmi = nmi, timestamp = timestamp1, consumption = BigDecimal("1.1")) // already exists
        )

        whenever(nemParser.parseInput(any())).thenReturn(Pair(parsedReadings, null))
        whenever(
            meterReadingRepository.findAllByNmiInAndTimestampIn(
                any(), any()
            )
        ).thenReturn(existingReadings)


        meterReadingIngestionService.ingestMeterReadings(MockMultipartFile("file", ByteArray(0)))


        val expectedToBeSaved = listOf(
            MeterReading(nmi = nmi, timestamp = timestamp2, consumption = BigDecimal("2.2"))
        )
        verify(meterReadingRepository).saveAll(expectedToBeSaved)
    }

    @Test
    fun `SHOULD throw InvalidNEMStructureException WHEN structure is wrong`() {
        val errors = listOf(ErrorReport("NEM1201009", "300,20050301,0,0,0,0,0", "error msg"))
        whenever(nemParser.parseInput(any()))
            .doReturn(Pair(null, errors))
        val inputStream = ByteArrayInputStream("testInput".toByteArray())
        val mockMultipartFile = MockMultipartFile(
            "file",
            "test.csv",
            "text/csv",
            inputStream
        )
        assertThrows<InvalidNEMStructureException> { meterReadingIngestionService.ingestMeterReadings(mockMultipartFile) }
    }
}