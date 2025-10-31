package vn.vietlife.lisservice.business.event

import java.util.UUID

class LisTestResult2HisEvent(
    val barcode: String,
    val testResults: List<vn.vietlife.lisservice.business.event.TestResult2HisDTO>
)

class TestResult2HisDTO {
    var serviceId: UUID? = null

    var parameterId: UUID? = null

    var typeData: String? = null

    var resultValue: String? = null

    var unit: String? = null

    var referenceRange: String? = null

    var abnormalFlag: String? = null
}