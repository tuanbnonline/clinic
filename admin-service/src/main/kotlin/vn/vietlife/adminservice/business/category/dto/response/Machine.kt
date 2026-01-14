package vn.vietlife.adminservice.business.category.dto.response

import java.util.*

interface MachineRes{
    var machineId: UUID?
    var code: String?
    var name: String?
    var codeLis: String?
}

interface ModalityInfor{
    var hisCode: String?
    var modalityName: String?
    var group: String?
}