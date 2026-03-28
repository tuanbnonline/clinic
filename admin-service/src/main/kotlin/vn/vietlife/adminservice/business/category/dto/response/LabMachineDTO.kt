package vn.vietlife.adminservice.business.category.dto.response

import java.util.UUID

class LabMachineDTO(

    val id: UUID?,
    val code: String?,
    val name: String?,

    val siteId: UUID?,
    val siteCode: String?,
    val siteName: String?,

    val typeId: UUID?,
    val typeCode: String?,
    val typeName: String?,

    val groupId: UUID?,
    val groupCode: String?,
    val groupName: String?,

    val codeLis: String?,
    val isActive: Boolean?,
    val isLease: Boolean?,
    var codeAccount: String?,
    var manufacture: String?
)