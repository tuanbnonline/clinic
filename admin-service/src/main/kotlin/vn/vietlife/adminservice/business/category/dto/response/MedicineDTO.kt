package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Scope
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Medicine}
 */
data class MedicineDTO(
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
    var codeAccount: String? = null,
    var codeMoh: String? = null,
    var codeGlobal: String? = null,
    var codeVnIns: String? = null,
    var medType: Long? = null,
    var medTypeName: String? = null,
    var medGroup: Long? = null,
    var medGroupName: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var manufacturer: Long? = null,
    var manufacturerName: Long? = null,
    var national: Long? = null,
    var nationalName: Long? = null,
    var nameAp: String? = null,
    var shortName: String? = null,
    var activePharmaIngredient: String? = null,
    var strength: String? = null,
    var packaging: String? = null,
    var routeId: Long? = null,
    var routeName: Long? = null,
    var ingredients: String? = null,
    var unitStorageId: Long? = null,
    var unitStorageName: Long? = null,
    var unitUseId: Long? = null,
    var unitUseName: Long? = null,
    var dosageFormsId: Long? = null,
    var dosageFormsName: Long? = null,
    var pharmaPreparation: Long? = null,
    var pharmaPreparationName: Long? = null,
    var useManual: String? = null,
    var prescription: Boolean? = null,
    var vnNumDoc: String? = null,
    var vnIndexDoc: String? = null,
    var vnNameDoc: String? = null,
    var scope: Scope? = null,
    var integrationNational: Boolean? = null,
    var expireNotify: Int? = null,
    var notice: String? = null
) : Serializable