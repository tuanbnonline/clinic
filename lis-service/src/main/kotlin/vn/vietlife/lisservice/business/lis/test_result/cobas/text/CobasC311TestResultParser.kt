package vn.vietlife.lisservice.business.lis.test_result.cobas.text

import vn.vietlife.lisservice.business.lis.test_result.ETX
import vn.vietlife.lisservice.business.lis.test_result.STX

class CobasC311TestResultParser : CobasC311Parser {
    override fun parse(rawText: String): CobasC311Text {
        val lastSTXIndex = rawText.lastIndexOf(STX)
        val firstETXIndex = rawText.indexOf(ETX)
        val messageContent = rawText.substring(lastSTXIndex + 1, firstETXIndex)
        
        val records = messageContent.split('\r', '\n').filter { it.isNotBlank() }
        
        var sampleId: String? = null
        var patientId: String? = null
        var patientName: String? = null
        var birthDate: String? = null
        var sex: String? = null
        var race: String? = null
        var address: String? = null
        var messageControlId: String? = null
        val testResults = mutableListOf<CobasC311TestParameterResult>()
        
        records.forEach { record ->
            val fields = record.split('|')
            if (fields.isEmpty()) return@forEach
            
            when (fields[0]) {
                "H" -> {
                    // Header record
                    messageControlId = fields.getOrNull(2)
                }
                "P" -> {
                    // Patient record
                    patientId = fields.getOrNull(2)
                    patientName = fields.getOrNull(3)
                    birthDate = fields.getOrNull(4)
                    sex = fields.getOrNull(5)
                    race = fields.getOrNull(6)
                    address = fields.getOrNull(7)
                }
                "O" -> {
                    // Order record
                    sampleId = fields.getOrNull(2)
                }
                "R" -> {
                    // Result record
                    if (fields.size >= 8) {
                        val testIdRaw = fields[2]
                        val testCode = extractTestCode(testIdRaw)
                        val value = fields.getOrNull(3)?.trim().takeIf { !it.isNullOrEmpty() }
                        val unit = fields.getOrNull(4)?.trim().takeIf { !it.isNullOrEmpty() }
                        val flag = fields.getOrNull(6)?.trim().takeIf { !it.isNullOrEmpty() }
                        val status = fields.getOrNull(11)?.trim()
                        
                        // Chỉ giữ kết quả trạng thái Final (F) hoặc không có trạng thái
                        if (status == null || status == "F") {
                            testResults.add(
                                CobasC311TestParameterResult(
                                    code = testCode,
                                    value = value,
                                    unit = unit,
                                    flag = flag,
                                    status = status
                                )
                            )
                        }
                    }
                }
            }
        }
        
        return CobasC311Text(
            recordType = "R",
            messageControlId = messageControlId,
            sampleId = sampleId,
            patientId = patientId,
            patientName = patientName,
            birthDate = birthDate,
            sex = sex,
            race = race,
            address = address,
            testCodeList = testResults
        )
    }
    
    private fun extractTestCode(universalId: String): String {
        // Định dạng thường: ^GLU^ hoặc 01^GLU^serum
        if (universalId.contains('^')) {
            val comps = universalId.split('^')
            // Bỏ component rỗng đầu nếu bắt đầu bằng ^
            return comps.firstOrNull { it.isNotBlank() } ?: universalId
        }
        return universalId
    }
}
