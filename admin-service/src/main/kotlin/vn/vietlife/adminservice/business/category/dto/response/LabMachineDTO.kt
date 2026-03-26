package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Machine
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
    var codeLis: String? = null
    var isActive: Boolean = false

    constructor(machine: Machine, siteName: String?, typeCode: String?, groupCode: String?) {
        id = machine.id
        code = machine.code
        name = machine.name
        siteId = machine.siteId
        typeId = machine.typeId
        groupId = machine.groupId
        this.typeCode = typeCode
        this.groupCode = groupCode
        this.siteName = siteName
        this.codeLis = machine.codeLis
        this.isActive = machine.isActive
    }
}