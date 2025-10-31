package vn.vietlife.lisservice.business.lis.test_result.cobas.text

import vn.vietlife.lisservice.business.lis.test_result.cobas.ETX
import vn.vietlife.lisservice.business.lis.test_result.cobas.STX

class CobasC311InquiryParser : CobasC311Parser {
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
            }
        }
        
        return CobasC311Text(
            recordType = "I",
            messageControlId = messageControlId,
            sampleId = sampleId,
            patientId = patientId,
            patientName = patientName,
            birthDate = birthDate,
            sex = sex,
            race = race,
            address = address
        )
    }
}
