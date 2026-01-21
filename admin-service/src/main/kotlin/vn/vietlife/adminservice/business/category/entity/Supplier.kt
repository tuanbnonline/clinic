package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "SUPPLIER", name = "Nhà cung cấp")
@Entity
@Table(schema = "system", name = "sys_supplier_general")
class Supplier(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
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
    var timePayment: Int? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()