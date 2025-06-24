package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.MedicineInteraction
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.MedicineInteraction}
 */
data class MedicineInteractionDTO(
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
    var group: Long? = null,
    var groupCode: String? = null,
    var groupName: String? = null,
    var item: Long? = null,
    var itemCode: String? = null,
    var itemName: String? = null,
    var type: MedicineInteraction.Type? = null
) : Serializable {
    constructor(
        c: MedicineInteraction,
        medicineName: String?,
        groupCode: String?,
        groupName: String?,
        itemCode: String?,
        itemName: String?
    ) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        medicineId = c.medicineId,
        medicineName = medicineName,
        groupCode = groupCode,
        groupName = groupName,
        itemCode = itemCode,
        itemName = itemName,
        type = c.type,
    )
}