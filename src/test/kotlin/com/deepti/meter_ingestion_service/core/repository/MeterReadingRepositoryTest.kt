package com.deepti.meter_ingestion_service.core.repository

import com.deepti.meter_ingestion_service.core.model.MeterReading
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.time.LocalDateTime

@SpringBootTest
class MeterReadingRepositoryTest {
    @Autowired
    private lateinit var meterReadingRepository: MeterReadingRepository

    @BeforeEach
    fun setUp() {

        meterReadingRepository.deleteAll()
    }

    @Test
    fun `save and findById`() {
        val saved = meterReadingRepository.save(
            MeterReading(
                nmi = "NEM1201009",
                timestamp = LocalDateTime.of(2005, 3, 1, 7, 30),
                consumption = "0.461".toBigDecimal()
            )
        )

        val foundEntity = meterReadingRepository.findById(saved.id!!)

        assertThat(foundEntity).isNotNull
        assertThat(foundEntity).isPresent
        assertThat(foundEntity.get().nmi).isEqualTo("NEM1201009")
        assertThat(foundEntity.get().consumption).isEqualTo("0.461".toBigDecimal())
        assertThat(foundEntity.get().timestamp)
            .isEqualTo(LocalDateTime.of(2005, 3, 1, 7, 30))
    }
}