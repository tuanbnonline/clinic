package vn.vietlife.lisservice.business.lis.test_result.cobas.text

import vn.vietlife.lisservice.business.lis.test_result.cobas.STX


enum class CobasC311Classification(val value: String) {
    // ASTM Record Types
    HEADER("H"),
    PATIENT("P"),
    ORDER("O"),
    RESULT("R"),
    TERMINATOR("L"),
    
    // Inquiry types
    INQUIRY("I"),
    INQUIRY_WITH_PATIENT("IP"),
    
    // Result types
    RESULT_WITH_PATIENT("RP"),
    RERUN_RESULT("RR");

    companion object {
        fun parse(rawText: String): CobasC311Classification {
            val lastSTXIndex = rawText.lastIndexOf(STX)
            if (lastSTXIndex == -1) return HEADER
            
            val messageContent = rawText.substring(lastSTXIndex + 1)
            val firstRecord = messageContent.split('\r', '\n').firstOrNull { it.isNotBlank() }
            
            if (firstRecord == null) return HEADER
            
            val recordType = firstRecord.split('|').firstOrNull() ?: ""
            
            return when (recordType) {
                "H" -> HEADER
                "P" -> PATIENT
                "O" -> ORDER
                "R" -> RESULT
                "L" -> TERMINATOR
                "I" -> INQUIRY
                "IP" -> INQUIRY_WITH_PATIENT
                "RP" -> RESULT_WITH_PATIENT
                "RR" -> RERUN_RESULT
                else -> HEADER
            }
        }
    }
}
