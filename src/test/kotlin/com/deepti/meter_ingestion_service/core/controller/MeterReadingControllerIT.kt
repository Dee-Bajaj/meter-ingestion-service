package com.deepti.meter_ingestion_service.core.controller

import com.deepti.meter_ingestion_service.core.repository.MeterReadingRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.io.ClassPathResource
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MeterReadingControllerIT {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var meterReadingRepository: MeterReadingRepository

    @BeforeEach
    fun setup() {
        meterReadingRepository.deleteAll()
    }

    @Test
    fun `SHOULD ingest valid file and return 200`() {
        val file = ClassPathResource("test-data/valid_nem12.csv").file

        mockMvc.perform(
            multipart("/api/meter-readings/upload")
                .file(MockMultipartFile("file", file.name, "text/csv", file.readBytes()))
        )
            .andExpect(status().isOk)

        val allReadings = meterReadingRepository.findAll()
        val firstNMIGroup = allReadings.filter { it.nmi == "NEM1201009" }
        assertThat(allReadings).isNotEmpty()
        assertThat(firstNMIGroup).hasSize(192)
    }
}