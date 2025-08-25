package vn.vietlife.business.lis.test_result.au400.text

import vn.vietlife.business.lis.test_result.au400.ETX
import vn.vietlife.business.lis.test_result.au400.STX
import vn.vietlife.business.lis.test_result.au400.calculateBCC

open class SampleTestText {
    open lateinit var classification: String
    lateinit var rackNo: String
    lateinit var cupPosition: String
    lateinit var sampleType: String
    lateinit var sampleNo: String
    var sampleId: String? = " ".repeat(20)
        set(value) {
            field = value?.padStart(20, ' ')
        }

    val dummy = " ".repeat(4)

    var sex: String? = "0"
        set(value) {
            val sexList = listOf("0", "M", "F", "SP")
            val safeValue = value ?: "0"   // nếu null thì gán "0"
            if (safeValue !in sexList) {
                throw IllegalArgumentException("sex value not support")
            }
            field = safeValue
        }

    var age: String = " ".repeat(3)
        set(value) {
            val iValue = value.toInt()
            if (iValue > 150 || iValue < 0)
                throw IllegalArgumentException("age invalid")
            field = iValue.toString().padStart(3, '0')
        }

    var month: String = " ".repeat(2)
        set(value) {
            var iValue = value.toInt()
            if (iValue > 12 || iValue <= 0)
                throw IllegalArgumentException("month invalid")
            iValue = iValue - 1
            field = iValue.toString().padStart(2, '0')
        }
    var originalSampleId: String? = " ".repeat(20)
        set(value) {
            field = value?.padStart(20, '0')
        }
    var patientInfo1 = " ".repeat(20)
    var patientInfo2 = " ".repeat(20)
    var patientInfo3: String? = null
    var patientInfo4: String? = null
    var patientInfo5: String? = null
    var patientInfo6: String? = null
    val lastBlockIdNo = "E"
    lateinit var testCodeList: List<String>


}

class NormalSampleTestText : SampleTestText() {
    override var classification: String = "S "
    override fun toString(): String {
        val data = StringBuilder()
            .append(STX)
            .append(STX)
            .append(classification)
            .append(rackNo)
            .append(cupPosition)
            .append(sampleType)
            .append(sampleNo)
            .append(sampleId)
            .append(dummy)
            .append(lastBlockIdNo)
            .append(sex)
            .append(age)
            .append(month)
            .append(patientInfo1)
            .append(patientInfo2)
            .append(testCodeList.joinToString(""))
            .append(ETX)
            .append(ETX)
            .toString()
//        return data;
        val bcc = calculateBCC(data.toByteArray(Charsets.US_ASCII))
        return StringBuilder(data).append(bcc).toString()
    }
}

class RerunSampleTestText : SampleTestText() {
    override var classification: String = "SH"
    override fun toString(): String {
        val data = StringBuilder()
            .append(STX)
            .append(STX)
            .append(classification)
            .append(rackNo)
            .append(cupPosition)
            .append(sampleType)
            .append(sampleNo)
            .append(sampleId)
            .append(originalSampleId)
            .append(lastBlockIdNo)
            .append(testCodeList.joinToString(""))
            .append(ETX)
            .append(ETX)
            .toString()
//        return data;
        val bcc = calculateBCC(data.toByteArray(Charsets.US_ASCII))
        return StringBuilder(data).append(bcc).toString()
    }
}

class EndTRITransmissionText {
    val classification = "SE"
    override fun toString(): String {
        val data = StringBuilder()
            .append(STX)
            .append(STX)
            .append(classification)
            .append(ETX)
            .append(ETX)
            .toString()
//        return data;
        val bcc = calculateBCC(data.toByteArray(Charsets.US_ASCII))
        return StringBuilder(data)
            .append(bcc)
            .toString()
    }


}
