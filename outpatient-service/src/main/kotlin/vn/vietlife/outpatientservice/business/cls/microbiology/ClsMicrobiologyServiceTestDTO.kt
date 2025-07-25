package vn.vietlife.outpatientservice.business.cls.microbiology

import java.time.LocalDateTime

class ClsMicrobiologyServiceTestRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null
) {
//    Wet mount   //Soi tuoi|Nhuom
//    Culture  //Nuoi cay | Dinh danh
//
//    Susceptibility //Khang sinh do

}

//Soi tuoi|Nhuom
class WetMount_Stain(
    var method: Long? = null,
    var observationText: String? = null,
    var WBC_Count: Long? = null,
    var RBC_Count: Long? = null,
    var EpithelialCell_Count: Long? = null,
    var Bacteria_Count: Long? = null,
    var practiceMethod: Long? = null,

    )

class ClsMicrobiologyServiceTestResponse(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,

    )