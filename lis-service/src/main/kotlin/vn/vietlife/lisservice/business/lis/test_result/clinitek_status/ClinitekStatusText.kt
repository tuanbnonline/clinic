package vn.vietlife.lisservice.business.lis.test_result.clinitek_status

import vn.vietlife.lisservice.business.lis.test_result.LabTestParameterResult

class ClinitekStatusText(
    var patientId: String? = null,
    val testCodeList: List<LabTestParameterResult>? = null
)