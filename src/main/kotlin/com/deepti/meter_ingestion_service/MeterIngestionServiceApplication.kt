package com.deepti.meter_ingestion_service

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MeterIngestionServiceApplication

fun main(args: Array<String>) {
	runApplication<MeterIngestionServiceApplication>(*args)
}
