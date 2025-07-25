package vn.vietlife.outpatientservice.business.cls.microbiology

import java.time.LocalDateTime

class ClsMicrobiologyServiceTestRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,

    var wetMount: WetMount_Stain? = null,
    var culture: Culture? = null,
    var susceptibility: Susceptibility? = null,
) {
//

}

//Soi tuoi|Nhuom
class WetMount_Stain(
    var testId: Long? = null,
    var method: Long? = null,
    var observationText: String? = null,
    var wbcCount: Long? = null,
    var rbcCount: Long? = null,
    var epithelialCellCount: Long? = null,
    var bacteriaCount: Long? = null,
    var note: String? = null,
)

//    Culture  //Nuoi cay | Dinh danh
class Culture(
    var testId: Long? = null,
    var serviceId: Long? = null,
//    var cultivationStatus: CultivationStatus? = null,
    var noGrowthDuration: Int? = null,
    var organismId: Long? = null,
    var quantity: Long? = null,
    var identificationMethod: Long? = null,
    var cultureNote: String? = null,
)


//    Susceptibility //Khang sinh do
class Susceptibility(
    var testId: Long? = null,
    var method: Long? = null,
    var observationText: String? = null,
    var wbcCount: Long? = null,
    var rbcCount: Long? = null,
    var epithelialCellCount: Long? = null,
    var bacteriaCount: Long? = null,
    var note: String? = null,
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
    var wetMount: WetMount_Stain? = null,
    var culture: Culture? = null,
    var susceptibility: Susceptibility? = null,
)