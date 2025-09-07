package vn.vietlife.business.lis.test_result.au400.text

import vn.vietlife.business.lis.test_result.au400.AU400Parser
import vn.vietlife.business.lis.test_result.au400.ETX
import vn.vietlife.business.lis.test_result.au400.STX
import vn.vietlife.business.lis.test_result.au400._20_SPACE

class TestResultParser : AU400Parser {
    override fun parse(rawText: String): AU400Text {
        val lastSTXIndex = rawText.lastIndexOf(STX)
        val firstETXIndex = rawText.indexOf(ETX)
        val resultText = rawText.substring(lastSTXIndex + 1, firstETXIndex)

        val classification = resultText.substring(0..1)

        val rackNo = resultText.substring(2..5)

        val cupPosition = resultText.substring(6..7)

        val sampleType = resultText.substring(8, 9)

        val sampleNo = resultText.substring(9..12)

        val sampleId = resultText.substring(13..32).trim()

        val sex = resultText.substring(38..38)

        val age = resultText.substring(39..41)

        val month = resultText.substring(42..43)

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
        val lastSpaceIndex = resultText.lastIndexOf(_20_SPACE)
        val rawTestResult = resultText.substring(lastSpaceIndex + _20_SPACE.length)
        for (i in 0..rawTestResult.length - 1 step 10) {
            val rawTestParameter = rawTestResult.substring(i, i + 10)

            val parameterResult = AU400TestParameterResult(
                rawTestParameter.substring(0, 2).trim(),
                rawTestParameter.substring(2, 8).trim(),
                rawTestParameter.substring(8, 10).trim()
            )
            testResultList.add(parameterResult)
//            println(rawTestParameter) // 1 3 5 7 9
        }
        return testResultList
    }


}
