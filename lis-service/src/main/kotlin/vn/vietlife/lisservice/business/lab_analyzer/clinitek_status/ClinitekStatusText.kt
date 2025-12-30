package vn.vietlife.lisservice.business.lab_analyzer.clinitek_status

import vn.vietlife.lisservice.business.lab_analyzer.LabTestParameterResult

class ClinitekStatusText(
    var patientId: String? = null,
    val testCodeList: List<LabTestParameterResult>? = null
)