package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.SupplierContact
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.SupplierContact}
 */
data class SupplierContactDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var supplierId: Long? = null,
    var contactName: String? = null,
    var contactPhone: String? = null,
    var contactAddress: String? = null,
    var contactPosition: String? = null,
    var contactEmail: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false
) : Serializable {
    constructor(supplierContact: SupplierContact) : this(
        createdAt = supplierContact.createdAt,
        createdBy = supplierContact.createdBy,
        lastUpdatedAt = supplierContact.lastUpdatedAt,
        lastUpdateBy = supplierContact.lastUpdatedBy,
        id = supplierContact.id,
        supplierId = supplierContact.supplierId,
        contactName = supplierContact.contactName,
        contactPhone = supplierContact.contactPhone,
        contactAddress = supplierContact.contactAddress,
        contactPosition = supplierContact.contactPosition,
        contactEmail = supplierContact.contactEmail,
        isActive = supplierContact.isActive,
        isDeleted = supplierContact.isDeleted,
    )
}