package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.SupplierContact
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.SupplierContact}
 */
data class SupplierContactDTO(
    var id: UUID? = null,
    var supplierId: UUID? = null,
    var contactName: String? = null,
    var contactPhone: String? = null,
    var contactAddress: String? = null,
    var contactPosition: String? = null,
    var contactEmail: String? = null,
    var isActive: Boolean? = true
) : Serializable {
    constructor(supplierContact: SupplierContact) : this(
        id = supplierContact.id,
        supplierId = supplierContact.supplierId,
        contactName = supplierContact.contactName,
        contactPhone = supplierContact.contactPhone,
        contactAddress = supplierContact.contactAddress,
        contactPosition = supplierContact.contactPosition,
        contactEmail = supplierContact.contactEmail,
        isActive = supplierContact.isActive
    )
}