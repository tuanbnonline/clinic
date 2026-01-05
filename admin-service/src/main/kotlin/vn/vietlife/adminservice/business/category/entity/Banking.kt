package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*
import kotlin.jvm.Transient

@ResourceDef(code = "BANKING", name = "Ngân hàng")
@Entity
@Table(name = "sys_banking")
class Banking(
    var siteId: UUID? = null,
    var bankId: UUID? = null,
    var bankNumber: String? = null,
    var companyNumber: String? = null,
    @Transient
    var bankName: String? = null,
    @Transient
    var bankCode: String? = null,
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID?,
) : BaseEntity(), ICategory {
    constructor(b: Banking) : this(
        id = b.id,
        siteId = b.siteId,
        bankId = b.bankId,
        bankNumber = b.bankNumber,
        companyNumber = b.companyNumber,
    )

    constructor(
        b: Banking,
        cBank: Category?,
    ) : this(b) {
        bankName = cBank?.name
        bankCode = cBank?.code
    }
}