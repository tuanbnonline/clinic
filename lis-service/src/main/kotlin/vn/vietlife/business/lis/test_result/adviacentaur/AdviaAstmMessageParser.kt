package vn.vietlife.business.lis.test_result.adviacentaur

import vn.vietlife.business.lis.test_result.LabTestInquiry

/**
 * Parser cho ASTM message của ADVIA Centaur CP
 * Theo pattern của AU400
 */
class AdviaAstmMessageParser {
    
    fun parse(rawText: String): AdviaAstmMessage {
        val records = rawText.split('\r').filter { it.isNotBlank() }
        
        val header = records.firstOrNull { it.startsWith("H|") }
        val patient = records.firstOrNull { it.startsWith("P|") }
        val orders = records.filter { it.startsWith("O|") }
        val results = records.filter { it.startsWith("R|") }
        val query = records.firstOrNull { it.startsWith("Q|") }
        val terminator = records.firstOrNull { it.startsWith("L|") }
        
        return AdviaAstmMessage(
            header = header,
            patient = patient,
            orders = orders,
            results = results,
            query = query,
            terminator = terminator
        )
    }
}

/**
 * ASTM Message data class
 */
data class AdviaAstmMessage(
    val header: String?,
    val patient: String?,
    val orders: List<String>,
    val results: List<String>,
    val query: String?,
    val terminator: String?
) {
    
    fun isInquiry(): Boolean {
        return query != null
    }
    
    fun isTestResult(): Boolean {
        return results.isNotEmpty() && terminator != null
    }
    
    fun getSampleId(): String? {
        return orders.firstOrNull()?.split('|')?.getOrNull(2)?.trim()
    }
    
    fun getTestResults(): List<AdviaTestResult> {
        return results.map { record ->
            val fields = record.split('|')
            AdviaTestResult(
                testCode = extractTestCode(fields.getOrNull(2) ?: ""),
                value = fields.getOrNull(3)?.trim(),
                unit = fields.getOrNull(4)?.trim(),
                flag = fields.getOrNull(6)?.trim()
            )
        }
    }
    
    fun createResponse(labTestInquiry: LabTestInquiry): String {
        // Tạo ASTM response message
        val header = "H|\\^&|||HOST^1.0|||||||P|1"
        val order = orders.firstOrNull() ?: ""
        val response = "O|1|${getSampleId()}|^${labTestInquiry.labTestCodeList.joinToString("^")}^|||||||||||||||||||||||F"
        val terminator = "L|1|N"
        
        return "$header\r$order\r$response\r$terminator"
    }
    
    private fun extractTestCode(universalTestId: String): String {
        return universalTestId.split('^').getOrNull(1) ?: universalTestId
    }
}

data class AdviaTestResult(
    val testCode: String,
    val value: String?,
    val unit: String?,
    val flag: String?
)
