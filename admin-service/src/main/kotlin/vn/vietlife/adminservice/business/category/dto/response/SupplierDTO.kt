package vn.vietlife.adminservice.business.category.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import vn.vietlife.adminservice.business.category.entity.Supplier
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Supplier}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class SupplierDTO(
    var id: UUID? = null,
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
    var isActive: Boolean? = true,
    var timePayment: Int? = null,
) : Serializable {
    constructor(supplier: Supplier) : this(
        id = supplier.id,
        code = supplier.code,
        name = supplier.name,
        isWholeSale = supplier.isWholeSale,
        type = supplier.type,
        orgGroup = supplier.orgGroup,
        administrativeUnit = supplier.administrativeUnit,
        orgAddress = supplier.orgAddress,
        orgFullAddress = supplier.orgFullAddress,
        orgPhone = supplier.orgPhone,
        orgFax = supplier.orgFax,
        orgEmail = supplier.orgEmail,
        orgWebsite = supplier.orgWebsite,
        registNumber = supplier.registNumber,
        taxCode = supplier.taxCode,
        taxAuthority = supplier.taxAuthority,
        bankName = supplier.bankName,
        accountNumber = supplier.accountNumber,
        represName = supplier.represName,
        represPosition = supplier.represPosition,
        represAddress = supplier.represAddress,
        represPhone = supplier.represPhone,
        represEmail = supplier.represEmail,
        orderNum = supplier.orderNum,
        notes = supplier.notes,
        accSwSupplierId = supplier.accSwSupplierId,
        accSwSupplierCode = supplier.accSwSupplierCode,
        accSwSupplierName = supplier.accSwSupplierName,
        isActive = supplier.isActive,
        timePayment = supplier.timePayment,
    )
}