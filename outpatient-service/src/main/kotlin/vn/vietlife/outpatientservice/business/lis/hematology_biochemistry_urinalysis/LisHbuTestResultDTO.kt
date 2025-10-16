package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import java.util.*

class LisHbuResult(
    val barcode: String,
    val testResults: List<LisHbuTestResult>? = listOf()
)

class LisHbuTestResult(
    val serviceId: UUID? = null,
    val parameterId: UUID? = null,
    val typeData: String? = null,
    val resultValue: String? = null,
    val unit: String? = null,
    val referenceRange: String? = null,
    val abnormalFlag: String? = null
)