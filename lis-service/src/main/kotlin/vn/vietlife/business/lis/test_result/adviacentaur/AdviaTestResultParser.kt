package vn.vietlife.business.lis.test_result.adviacentaur

/**
 * Parser cho ASTM message của ADVIA Centaur CP
 * Theo pattern của AU400
 */

class AdviaTestResult(
    val productCode: String,
    val value: String?,
    val unit: String? = null,
    val flag: String? = null
)

class AstmRecord(
    val sequence: Int,
    val record: String?
)

class AdviaAstmMessage {
    var header: String? = null
    var resultGroup: MutableList<SampleRecordGroup> = mutableListOf()
    var queryGroup: MutableList<QueryRecord> = mutableListOf()
    var terminator: String? = null

    fun isInquiry(): Boolean {
        return resultGroup.isNotEmpty()
    }

    fun isTestResult(): Boolean {
        return resultGroup.isNotEmpty()
    }
}

//    fun getSampleId(): String? {
//        return orders.firstOrNull()?.split('|')?.getOrNull(2)?.trim()
//    }
//
//    fun getTestResults(): List<AdviaTestResult> {
//        return results.map { record ->
//            val fields = record.split('|')
//            AdviaTestResult(
//                testCode = extractTestCode(fields.getOrNull(2) ?: ""),
//                value = fields.getOrNull(3)?.trim(),
//                unit = fields.getOrNull(4)?.trim(),
//                flag = fields.getOrNull(6)?.trim()
//            )
//        }
//    }

//    fun createResponse(labTestInquiry: LabTestInquiry): String {
//        // Tạo ASTM response message
//        val header = "H|\\^&|||HOST^1.0|||||||P|1"
//        val order = ""//orders.firstOrNull() ?: ""
//        val response =
//            "O|1|${getSampleId()}|^${labTestInquiry.labTestCodeList.joinToString("^")}^|||||||||||||||||||||||F"
//        val terminator = "L|1|N"
//
//        return "$header\r$order\r$response\r$terminator"
//    }
//
//    private fun extractTestCode(universalTestId: String): String {
//        return universalTestId.split('^').getOrNull(1) ?: universalTestId
//    }

class SampleRecordGroup(
    val patient: String? = null,
    val sid: String,
    val orders: MutableList<AstmRecord>? = mutableListOf(),
    val results: MutableList<AstmRecord>? = mutableListOf()
) {
    fun getTestResults(): List<AdviaTestResult> {
        return results?.map { it ->
            val fields = it.record?.split('|')
            var value = fields?.getOrNull(3)?.trim()
            val hasNumber = value?.contains(Regex("""[+-]?\d+(\.\d+)?"""))
            if (hasNumber == true) {
                val regex = Regex("""[+-]?\d+(\.\d+)?""")
                val match = regex.find(value!!)?.value
                value = match?.trim()
            }
            AdviaTestResult(
                productCode = extractTestCode(fields?.getOrNull(2) ?: ""),
                value = value,
                unit = fields?.getOrNull(4)?.trim(),
                flag = fields?.getOrNull(6)?.trim()
            )
        } ?: listOf()
    }

    private fun extractTestCode(universalTestId: String): String {
        return universalTestId.split('^').getOrNull(3) ?: universalTestId
    }
}


class QueryRecord(
    val record: AstmRecord
)

class AdviaTestResultParser {
    fun parse(rawText: String): AdviaAstmMessage {
        val records = rawText
            .replace("\u0002", "") // STX
            .replace("\u0003", "") // ETX
            .replace("\u0004", "") // EOT
            .split('\r')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val message = AdviaAstmMessage()
        val resultMap = mutableMapOf<String, SampleRecordGroup>()
        var currentPatient: String? = null
        var currentSID: String? = null

        for (record in records) {
            val parts = record.split("|")
            if (parts.isEmpty()) continue

            val header = parts[0]
            val sequence = header.dropLast(1).toIntOrNull() ?: 0
            val type = header.last().toString()

            when (type) {
                "H" -> message.header = record
                "P" -> currentPatient = record
                "O" -> {
                    val sid = parts.getOrNull(2) ?: continue
                    currentSID = sid
                    val sampleGroup = resultMap.getOrPut(sid) {
                        SampleRecordGroup(
                            patient = currentPatient,
                            sid
                        )
                    }
                    sampleGroup.orders?.add(AstmRecord(sequence, record))
                }

                "R" -> currentSID?.let {
                    if (!record.contains("RLU|"))
                        resultMap[it]?.results?.add(AstmRecord(sequence, record))
                }

//                "C" -> currentSID?.let {
//                    sampleMap[it]?.comments?.add(AstmRecord(sequence, record))
//                }

                "Q" -> message.queryGroup.add(QueryRecord(AstmRecord(sequence, record)))

                "L" -> message.terminator = record
            }
        }
        message.resultGroup = resultMap.values.toMutableList()
        return message
    }
}

