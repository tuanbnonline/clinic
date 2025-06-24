package vn.vietlife.adminservice.business.category.dto.request

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Supplier}
 */
data class SupplierRequestDTO(
    val general: SupplierGeneralRequestDTO,
    val contacts: List<SupplierContactRequestDTO>,
    val goods: SupplierGoodRequestDTO,
) : Serializable

data class SupplierGeneralRequestDTO(
    var code: String? = null,
    var name: String? = null,
    var isWholeSale: Boolean? = false,
    var type: Long? = null,
    var orgGroup: Long? = null,
    var administrativeUnit: Long? = null,
    var orgAddress: String? = null,
    var orgFullAddress: String? = null,
    var orgPhone: String? = null,
    var orgFax: String? = null,
    var orgEmail: String? = null,
    var orgWebsite: String? = null,
    var registNumber: String? = null,
    var taxCode: String? = null,
    var taxAuthority: Long? = null,
    var bankName: String? = null,
    var accountNumber: String? = null,
    var represName: String? = null,
    var represPosition: String? = null,
    var represAddress: String? = null,
    var represPhone: String? = null,
    var represEmail: String? = null,
    var orderNum: Int? = null,
    var notes: String? = null,
    var accSwSupplierId: Long? = null,
    var accSwSupplierCode: String? = null,
    var accSwSupplierName: String? = null,
    var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
)

data class SupplierContactRequestDTO(
    var id: Long? = null,
    var supplierId: Long? = null,
    var contactName: String? = null,
    var contactPhone: String? = null,
    var contactAddress: String? = null,
    var contactPosition: String? = null,
    var contactEmail: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)

data class SupplierGoodRequestDTO(
    var id: Long
)