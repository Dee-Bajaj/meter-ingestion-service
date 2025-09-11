package com.deepti.meter_ingestion_service.core.parser

import com.deepti.meter_ingestion_service.core.model.ErrorReport
import com.deepti.meter_ingestion_service.core.validator.NEMStructureValidator
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.whenever
import java.io.ByteArrayInputStream
import java.math.BigDecimal
import java.time.LocalDateTime


@ExtendWith(MockitoExtension::class)
class NEMParserTest {

    @Mock
    private lateinit var nemStructureValidator : NEMStructureValidator

    @InjectMocks
    private lateinit var parser: NEMParser

    @Test
    fun `SHOULD parse sample NEM12 input into meter readings`() {
        whenever(nemStructureValidator.validateStructure(any())).doReturn(emptyList())
        val testInput = """
          100,NEM12,200506081149,UNITEDDP,NEMMCO
          200,NEM1201009,E1E2,1,E1,N1,01009,kWh,30,20050610
          300,20050301,0,0,0,0,0,0,0,0,0,0,0,0,0.461,0.810,0.568,1.234,1.353,1.507,1.344,1.773,0.848,1.271,0.895,1.327,1.013,1.793,0.988,0.985,0.876,0.555,0.760,0.938,0.566,0.512,0.970,0.760,0.731,0.615,0.886,0.531,0.774,0.712,0.598,0.670,0.587,0.657,0.345,0.231,A,,,20050310121004,20050310182204
          900
        """.trimIndent()

        val inputStream = ByteArrayInputStream(testInput.toByteArray())

        val result = parser.parseInput(inputStream)
        val parsedRows = result.first
        val failedRows = result.second

        assertEquals(48, parsedRows!!.size)
        assertEquals("NEM1201009", parsedRows.first().nmi)
        assertEquals(BigDecimal("0"), parsedRows.first().consumption)
        assertEquals(LocalDateTime.of(2005, 3, 1, 0, 0), parsedRows.first().timestamp)
        assertThat(failedRows).isNull()
    }

    @Test
    fun `SHOULD return failed rows WHEN some rows can't be parsed`() {
        whenever(nemStructureValidator.validateStructure(any())).doReturn(emptyList())
        val testInput = """
          100,NEM12,200506081149,UNITEDDP,NEMMCO
          200,NEM1201009,E1E2,1,E1,N1,01009,kWh,30,20050610
          300,20051,0,0,0,0,0,0,0,0,0,0,0,0,0.461,0.810,0.568,1.234,1.353,1.507,1.344,1.773,0.848,1.271,0.895,1.327,1.013,1.793,0.988,0.985,0.876,0.555,0.760,0.938,0.566,0.512,0.970,0.760,0.731,0.615,0.886,0.531,0.774,0.712,0.598,0.670,0.587,0.657,0.345,0.231,A,,,20050310121004,20050310182204
          900
        """.trimIndent()

        val inputStream = ByteArrayInputStream(testInput.toByteArray())

        val failedRows = parser.parseInput(inputStream).second

        assertThat(failedRows).isNotNull
        assertThat(failedRows?.first()?.errorMsg).contains("Text '20051' could not be parsed at index 4")
    }

    @Test
    fun `SHOULD return errors WHEN structure is invalid`() {
        whenever(nemStructureValidator.validateStructure(any()))
            .doReturn(listOf(ErrorReport(null, "1", "File must start with header record (100)")))
        val testInput = """
          200,NEM1201009,E1E2,1,E1,N1,01009,kWh,30,20050610
          300,20051,0,0,0,0,0,0,0,0,0,0,0,0,0.461,0.810,0.568,1.234,1.353,1.507,1.344,1.773,0.848,1.271,0.895,1.327,1.013,1.793,0.988,0.985,0.876,0.555,0.760,0.938,0.566,0.512,0.970,0.760,0.731,0.615,0.886,0.531,0.774,0.712,0.598,0.670,0.587,0.657,0.345,0.231,A,,,20050310121004,20050310182204
          900
        """.trimIndent()

        val inputStream = ByteArrayInputStream(testInput.toByteArray())

        val result =  parser.parseInput(inputStream)
        val passedRows = result.first
        val failedRows = result.second

        assertThat(passedRows).isNull()
        assertThat(failedRows).isNotNull
        assertThat(failedRows?.first()?.errorMsg).contains("File must start with header record (100)")
    }
}