package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "INVOICE_ORG", name = "Đơn vị xuất hóa đơn")
@Entity
@Table(schema = "hms", name = "invoice_org")
class InvoiceOrg(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var invoiceType: UUID? = null, //lay tu danh muc dung chung co group = invoice_type
    var taxNumber: String? = null,
    var administrativeUnit: UUID? = null,
    var orgAddress: String? = null,
    var orgFullAddress : String? = null,
    var representativeName : String? = null,
    var phoneNumber : String? = null,
    var email: String? = null,
    var fax: String? = null,
    var bankNumber: String? = null,
    var bankId: UUID? = null,
    @Column(nullable = false)
    open var isDeleted: Boolean = false,
) {
}