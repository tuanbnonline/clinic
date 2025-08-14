package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_supplier_general")
class Supplier(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String,
    var isWholeSale: Boolean? = false,
    var type: UUID? = null,
    var orgGroup: UUID,
    var administrativeUnit: UUID,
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
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}