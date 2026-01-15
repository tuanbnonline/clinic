package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Supplier}
 */
data class SupplierResponseDTO(
    val general: SupplierGeneralResponseDTO,
    val contacts: List<SupplierContactResponseDTO>,
    val goods: SupplierGoodResponseDTO,
) : Serializable

data class SupplierGeneralResponseDTO(
    var id: String? = null,
    var code: String? = null,
    var name: String? = null,
    var isWholeSale: Boolean? = false,
    var type: UUID? = null,
    var orgGroup: UUID? = null,
    var administrativeUnit: UUID? = null,
    var orgAddress: String? = null,
    var orgFullAddress: String? = null,
    var orgPhone: String? = null,
    var orgFax: String? = null,
    var orgEmail: String? = null,
    var orgWebsite: String? = null,
    var registNumber: String? = null,
    var taxCode: String? = null,
    var taxAuthority: UUID? = null,
    var bankName: String? = null,
    var accountNumber: String? = null,
    var represName: String? = null,
    var represPosition: String? = null,
    var represAddress: String? = null,
    var represPhone: String? = null,
    var represEmail: String? = null,
    var orderNum: Int? = null,
    var notes: String? = null,
    var accSwSupplierId: UUID? = null,
    var accSwSupplierCode: String? = null,
    var accSwSupplierName: String? = null,
    var timePayment: Int? = null,
)

data class SupplierContactResponseDTO(
    var id: UUID? = null,
    var supplierId: String? = null,
    var contactName: String? = null,
    var contactPhone: String? = null,
    var contactAddress: String? = null,
    var contactPosition: String? = null,
    var contactEmail: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)

data class SupplierGoodResponseDTO(
    var id: UUID? = null
)