package vn.vietlife.lisservice.business.lis.test_result.au400.text

class AU400Text(
    val classification: String,
    val unitNo: String? = null,
    val rackNo: String? = null,
    val cupPosition: String? = null,
    val sampleType: String? = null,
    val sampleNo: String? = null,
    val sampleId: String? = null,
    val originalSampleId: String? = null,
    val sex: String? = null,
    val age: Int? = null,
    val month: Int? = null,
    val patientInfo1: String? = null,
    val patientInfo2: String? = null,
    var patientInfo3: String? = null,
    var patientInfo4: String? = null,
    var patientInfo5: String? = null,
    var patientInfo6: String? = null,
    val testCodeList: List<AU400TestParameterResult>? = null
)
