package vn.vietlife.lisservice.business.lis.test_result.au400.text

import vn.vietlife.lisservice.business.lis.test_result.ETX
import vn.vietlife.lisservice.business.lis.test_result.STX
import vn.vietlife.lisservice.business.lis.test_result.au400.AU400Parser

class TRIInquiryParser : AU400Parser {
    override fun parse(rawText: String): AU400Text {
    val lastSTXIndex = rawText.lastIndexOf(STX) // Vị trí STX cuối
        val firstETXIndex = rawText.indexOf(ETX)
    val resultText = rawText.substring(lastSTXIndex + 1, firstETXIndex) // Payload giữa STX..ETX

        val classification = resultText.substring(0..1)

        val rackNo = resultText.substring(2..5).trim()

        val cupPosition = resultText.substring(6..7).trim()

        val sampleType = resultText.substring(8, 9)

        val sampleNo = resultText.substring(9..12).trim()

        val sampleId = resultText.substring(13..32).trim()

        return AU400Text(
            classification = classification,
            rackNo = rackNo,
            cupPosition = cupPosition,
            sampleNo = sampleNo,
            sampleType = sampleType,
            sampleId = sampleId,
        )
    }
}
