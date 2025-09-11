package com.deepti.meter_ingestion_service.core.validator

import com.deepti.meter_ingestion_service.core.model.ErrorReport
import org.springframework.stereotype.Component

@Component
class NEMStructureValidator {

    fun validateStructure(lines: List<String>): List<ErrorReport> {
        val errors = mutableListOf<ErrorReport>()
        if (lines.isEmpty()) {
            errors.add(ErrorReport(null, "0", "File is empty"))
            return errors
        }

        if (!lines.first().startsWith(HEADER_INDICATOR))
            errors.add(ErrorReport(null, "1", "File must start with header record (100)"))

        if (!lines.last().startsWith(FOOTER_INDICATOR)) errors.add(
            ErrorReport(
                null,
                lines.size.toString(),
                "File must end end of data indicator (900)"
            )
        )

        if(lines.size < 2 || !lines[1].startsWith(NMI_DATA_INDICATOR))
            errors.add(ErrorReport(null, "2", "File must have nmi data record (200)"))

        if(lines.size < 3 || !lines[2].startsWith(INTERVAL_DATA_INDICATOR))
            errors.add(ErrorReport(null, "3", "File must have interval data(300)"))

        return errors
    }

    companion object{
        const val HEADER_INDICATOR = "100"
        const val FOOTER_INDICATOR = "900"
        const val NMI_DATA_INDICATOR = "200"
        const val INTERVAL_DATA_INDICATOR = "300"
    }
}