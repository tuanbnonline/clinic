package vn.vietlife.lisservice.business.lab_analyzer.celldyn3200

import vn.vietlife.lisservice.business.lab_analyzer.LabTestParameterResult


class CellDyn3200InstrumentText(
    var sequenceNumber: Int? = 0,
    var specimenType: String? = null,
    var patientId: String? = null,
    var specimenId: String? = null,
    var specimenSex: String? = null,
    var specimenDOB: String? = null,
    val testCodeList: List<LabTestParameterResult>? = null
)


class CellDyn3200HostText