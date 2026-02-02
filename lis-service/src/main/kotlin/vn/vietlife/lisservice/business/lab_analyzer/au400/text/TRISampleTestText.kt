package vn.vietlife.lisservice.business.lab_analyzer.au400.text

import vn.vietlife.lisservice.business.lab_analyzer.ETX
import vn.vietlife.lisservice.business.lab_analyzer.STX
import vn.vietlife.lisservice.business.lab_analyzer.au400.calculateBCC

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

    var sex: String? = "0" // 0: chưa thiết lập, M: Nam, F: Nữ, SP: Không xác định
        set(value) {
            val sexList = listOf("0", "M", "F", "SP") // Danh sách giá trị hợp lệ
            val safeValue = value ?: "0"   // nếu null thì gán "0"
            if (safeValue !in sexList) {
                throw IllegalArgumentException("Giá trị giới tính không hỗ trợ")
            }
            field = safeValue
        }

    var age: String = " ".repeat(3) // Tuổi (3 ký tự padding)
        set(value) {
            if (value.isNotEmpty()) {
                val iValue = value.toInt()
                if (iValue > 150 || iValue < 0)
                    throw IllegalArgumentException("Tuổi không hợp lệ")

                field = iValue.toString().padStart(3, '0')
            }
        }

    var month: String = " ".repeat(2) // Tháng (2 ký tự)
        set(value) {
            var iValue = value.toInt()
            if (iValue > 12 || iValue <= 0)
                throw IllegalArgumentException("Tháng không hợp lệ")
            iValue = iValue - 1
            field = iValue.toString().padStart(2, '0')
        }
    var originalSampleId: String? = " ".repeat(20) // ID mẫu gốc (khi rerun)
        set(value) {
            field = value?.padStart(20, '0')
        }
    var patientInfo1 = " ".repeat(20)
    var patientInfo2 = " ".repeat(20)
    var patientInfo3: String? = null
    var patientInfo4: String? = null
    var patientInfo5: String? = null
    var patientInfo6: String? = null
    val lastBlockIdNo = "E" // Ký tự đánh dấu cuối block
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
            .append(testCodeList.joinToString("")) // Ghép mã test liền nhau
            .append(ETX)
            .append(ETX)
            .toString()
//        Có thể trả trực tiếp nếu thiết bị không yêu cầu BCC
        val bcc = calculateBCC(data.toByteArray(Charsets.US_ASCII)) // Tính BCC XOR
        return StringBuilder(data).toString()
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
            .append(testCodeList.joinToString("")) // Liệt kê danh sách test
            .append(ETX)
            .append(ETX)
            .toString()
//        Có thể trả trực tiếp nếu thiết bị không yêu cầu BCC
        val bcc = calculateBCC(data.toByteArray(Charsets.US_ASCII)) // Tính BCC
        return StringBuilder(data).toString()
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
//        Có thể trả trực tiếp nếu không cần BCC
//        val bcc = calculateBCC(data.toByteArray(Charsets.US_ASCII)) // BCC cho frame kết thúc
        return StringBuilder(data)
//            .append(bcc)
            .toString()
    }


}
