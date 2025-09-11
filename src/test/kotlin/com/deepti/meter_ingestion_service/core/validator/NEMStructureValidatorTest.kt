package com.deepti.meter_ingestion_service.core.validator

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class NEMStructureValidatorTest {

    @InjectMocks
    private lateinit var nemStructureValidator: NEMStructureValidator

    @Test
    fun `SHOULD return no errors WHEN structure is VALID`() {
        val lines = listOf(
            "100,header",
            "200,NEM1234,...",
            "300,20240101,...",
            "900,end"
        )

        val errors = nemStructureValidator.validateStructure(lines)

        assertTrue(errors.isEmpty())
    }

    @Test
    fun `SHOULD return error WHEN header is missing`() {
        val lines = listOf(
            "101,wrong",
            "200,NEM1234,...",
            "300,20240101,...",
            "900,end"
        )

        val errors = nemStructureValidator.validateStructure(lines)

        assertTrue(errors.any { it.line == "1" && it.errorMsg.contains("100") })
    }

    @Test
    fun `SHOULD return error WHEN footer is missing`() {
        val lines = listOf(
            "100,header",
            "200,NEM1234,...",
            "300,20240101,...",
            "999,not-end"
        )

        val errors = nemStructureValidator.validateStructure(lines)

        assertTrue(errors.any { it.line == "4" && it.errorMsg.contains("900") })
    }

    @Test
    fun `SHOULD return error WHEN second line is not 200`() {
        val lines = listOf(
            "100,header",
            "300,20240101,...",
            "300,20240101,...",
            "900,end"
        )

        val errors = nemStructureValidator.validateStructure(lines)

        assertTrue(errors.any { it.line == "2" && it.errorMsg.contains("200") })
    }

    @Test
    fun `SHOULD return error WHEN third line is not 300`() {
        val lines = listOf(
            "100,header",
            "200,NEM1234,...",
            "201,invalid",
            "900,end"
        )

        val errors = nemStructureValidator.validateStructure(lines)

        assertTrue(errors.any { it.line == "3" && it.errorMsg.contains("300") })
    }

    @Test
    fun `SHOULD return error for empty file`() {
        val lines = emptyList<String>()

        val errors = nemStructureValidator.validateStructure(lines)

        assertTrue(errors.any { it.line == "0" && it.errorMsg.contains("empty") })
    }
}