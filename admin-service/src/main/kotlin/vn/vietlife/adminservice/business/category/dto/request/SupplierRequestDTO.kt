package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Supplier}
 */
data class SupplierRequestDTO(
    @field:Valid
    val general: SupplierGeneralRequestDTO = SupplierGeneralRequestDTO(),
    val contacts: List<SupplierContactRequestDTO> = mutableListOf(),
    val goods: SupplierGoodRequestDTO = SupplierGoodRequestDTO(),
) : Serializable

data class SupplierGeneralRequestDTO(
    var code: String? = null,
    @field:NotNull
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
    @field:NotNull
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

data class SupplierContactRequestDTO(
    var id: UUID? = null,
    var supplierId: UUID? = null,
    var contactName: String? = null,
    var contactPhone: String? = null,
    var contactAddress: String? = null,
    var contactPosition: String? = null,
    var contactEmail: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)

data class SupplierGoodRequestDTO(
    var id: UUID? = null,
)