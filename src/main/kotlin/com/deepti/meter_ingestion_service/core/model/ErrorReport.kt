package com.deepti.meter_ingestion_service.core.model

data class ErrorReport(
    val nmi: String?,
    val line: String,
    val errorMsg: String
)