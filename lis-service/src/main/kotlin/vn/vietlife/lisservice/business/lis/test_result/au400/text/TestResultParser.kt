package vn.vietlife.lisservice.business.lis.test_result.au400.text

import vn.vietlife.lisservice.business.lis.test_result.ETX
import vn.vietlife.lisservice.business.lis.test_result.STX
import vn.vietlife.lisservice.business.lis.test_result.au400.AU400Parser
import vn.vietlife.lisservice.business.lis.test_result.au400._20_SPACE

class TestResultParser : AU400Parser {
    override fun parse(rawText: String): AU400Text {
    val lastSTXIndex = rawText.lastIndexOf(STX) // Lấy vị trí STX cuối (khung gần nhất)
        val firstETXIndex = rawText.indexOf(ETX)
    val resultText = rawText.substring(lastSTXIndex + 1, firstETXIndex) // Payload giữa STX..ETX

    val classification = resultText.substring(0..1) // 2 ký tự phân loại frame

    val rackNo = resultText.substring(2..5) // Số rack (4 ký tự) - barcode dan tren rack

    val cupPosition = resultText.substring(6..7) // Vị trí cốc

    val sampleType = resultText.substring(8, 9) // Loại mẫu

    val sampleNo = resultText.substring(9..12) // Số mẫu nội bộ

    val sampleId = resultText.substring(13..32).trim() // Sample ID (20 ký tự)

    val sex = resultText.substring(38..38) // Giới tính

    val age = resultText.substring(39..41) // Tuổi (3 ký tự, padding)

    val month = resultText.substring(42..43) // Tháng (2 ký tự)

        return AU400Text(
            classification = classification,
            rackNo = if (rackNo.trim().isNotEmpty()) rackNo else null,
            cupPosition = if (cupPosition.trim().isNotEmpty()) cupPosition else null,
            sampleNo = if (sampleNo.trim().isNotEmpty()) sampleNo else null,
            sampleType = sampleType,
            sampleId = if (sampleId.trim().isNotEmpty()) sampleId else null,
            sex = sex,
            age = if (age.trim().isNotEmpty()) age.toInt() else null,
            month = if (month.trim().isNotEmpty()) month.toInt() else null,
            testCodeList = parserTestResult(resultText)
        )
    }

    fun parserTestResult(resultText: String): List<AU400TestParameterResult> {
        val testResultList = mutableListOf<AU400TestParameterResult>()
    val lastSpaceIndex = resultText.lastIndexOf(_20_SPACE) // Tìm chuỗi 20 space cuối để xác định phần test
        val rawTestResult = resultText.substring(lastSpaceIndex + _20_SPACE.length)
        for (i in 0..rawTestResult.length - 1 step 10) {
            val rawTestParameter = rawTestResult.substring(i, i + 10) // Mỗi test 10 ký tự

            val parameterResult = AU400TestParameterResult(
                rawTestParameter.substring(0, 2).trim(),
                rawTestParameter.substring(2, 8).trim(),
                rawTestParameter.substring(8, 10).trim()
            )
            testResultList.add(parameterResult)
        }
        return testResultList
    }


}
