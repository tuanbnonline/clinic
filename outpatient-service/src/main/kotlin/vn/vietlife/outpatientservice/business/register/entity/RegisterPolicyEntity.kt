package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "hms_register_policy")
@ErrorCode("HRP")
class RegisterPolicyEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var registerId: UUID? = null,
    var registerDate: LocalDate? = null,
    var comboId: UUID? = null,
    var voucherId: UUID? = null,
    var promotionId: UUID? = null,
    var memberCardId: UUID? = null,
    var pricePolicyId: UUID? = null,
) : BaseEntity()