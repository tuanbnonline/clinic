package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_supplier_general")
class Supplier(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var code: String? = null,
    var name: String,
    var isWholeSale: Boolean? = false,
    var type: Long? = null,
    var orgGroup: Long,
    var administrativeUnit: Long,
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
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}