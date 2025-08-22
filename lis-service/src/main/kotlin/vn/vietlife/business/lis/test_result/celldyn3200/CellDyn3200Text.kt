package vn.vietlife.business.lis.test_result.celldyn3200

import vn.vietlife.business.lis.test_result.LabTestParameterResult


class CellDyn3200InstrumentText(
    var sequenceNumber: Int? = 0,
    var specimenType: String? = null,
    var patientId: String? = null,
    var specimenId: String? = null,
    var specimenSex: String? = null,
    var specimenDOB: String? = null,
    val testCodeList: List<LabTestParameterResult>? = null
)


class CellDyn3200HostText(
//    var specimenId: String? = null,
//    specimenNam
//    var specimenType: String? = null,
//    var patientId: String? = null,
//
//    var specimenSex: String? = null,
//    var specimenDOB: String? = null
)