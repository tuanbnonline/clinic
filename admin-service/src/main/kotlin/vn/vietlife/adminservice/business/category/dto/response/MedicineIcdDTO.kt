package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.MedicineIcd
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.MedicineIcd}
 */
data class MedicineIcdDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var medicineId: Long? = null,
    var medicineName: String? = null,
    var icdGroup: Long? = null,
    var icdGroupName: String? = null,
    var icd: Long? = null,
    var icdName: String? = null,
    var type: MedicineIcd.Type? = null
) : Serializable {
    constructor(
        c: MedicineIcd,
        medicineName: String?,
        icdGroupName: String?,
        icdName: String?
    ) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        medicineId = c.medicineId,
        medicineName = medicineName,
        icdGroup = c.icdGroup,
        icdGroupName = icdGroupName,
        icd = c.icd,
        icdName = icdName,
        type = c.type,
    )
}