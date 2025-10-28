package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.MedicineInteraction
import vn.vietlife.core.constant.admin.MedicineInteractionType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.MedicineInteraction}
 */
data class MedicineInteractionDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var medicineId: UUID? = null,
    var medicineName: String? = null,
    var group: UUID? = null,
    var groupCode: String? = null,
    var groupName: String? = null,
    var item: UUID? = null,
    var itemCode: String? = null,
    var itemName: String? = null,
    var type: MedicineInteractionType? = null
) : Serializable {
    constructor(
        c: MedicineInteraction,
        medicineName: String?,
        groupCode: String?,
        groupName: String?,
        itemCode: String?,
        itemName: String?
    ) : this(
        id = c.id,
        description = c.description,
        isActive = c.isActive,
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