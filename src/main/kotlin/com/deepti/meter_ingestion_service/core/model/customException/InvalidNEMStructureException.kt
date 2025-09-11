package com.deepti.meter_ingestion_service.core.model.customException

import com.deepti.meter_ingestion_service.core.model.ErrorReport

class InvalidNEMStructureException(msg: String, val errors: List<ErrorReport>?): RuntimeException(msg)