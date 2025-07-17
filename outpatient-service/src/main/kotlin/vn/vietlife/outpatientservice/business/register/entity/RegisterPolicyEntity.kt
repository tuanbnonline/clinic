package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate

@Entity
@Table(name = "hms_register_policy")
@ErrorCode("HRP")
class RegisterPolicyEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var registerId: Long? = null,
    var registerDate: LocalDate? = null,
    var comboId: Long? = null,
    var voucherId: Long? = null,
    var promotionId: Long? = null,
    var memberCardId: Long? = null,
    var pricePolicyId: Long? = null,
) : BaseEntity()