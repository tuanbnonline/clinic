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
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var medicineId: Long? = null,
    var medicineName: Long? = null,
    var icdGroup: Long? = null,
    var icdGroupName: Long? = null,
    var icd: Long? = null,
    var icdName: Long? = null,
    var type: MedicineIcd.Type? = null
) : Serializable