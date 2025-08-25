package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.LabMachine
import java.util.UUID

class LabMachineDTO {
    var id: UUID? = null
    var code: String? = null
    var name: String? = null
    var siteId: UUID? = null
    var siteCode: String? = null
    var siteName: String? = null
    var typeId: UUID? = null
    var typeCode: String? = null
    var typeName: String? = null
    var groupId: UUID? = null
    var groupCode: String? = null
    var groupName: String? = null

    constructor(labMachine: LabMachine, siteCode: String?, typeCode: String?, groupCode: String?) {
        id = labMachine.id
        code = labMachine.code
        name = labMachine.name
        siteId = labMachine.siteId
        typeId = labMachine.typeId
        groupId = labMachine.groupId
        this.siteCode = siteCode
        this.typeCode = typeCode
        this.groupCode = groupCode
    }
}