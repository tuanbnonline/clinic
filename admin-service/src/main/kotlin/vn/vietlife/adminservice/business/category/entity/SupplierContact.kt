package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_supplier_contact")
class SupplierContact(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var supplierId: UUID? = null,
    var contactName: String? = null,
    var contactPhone: String? = null,
    var contactAddress: String? = null,
    var contactPosition: String? = null,
    var contactEmail: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}