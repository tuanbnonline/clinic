package vn.vietlife.outpatientservice.business.register.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.math.BigDecimal
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface RegisterPolicyProjection {
    fun getId(): UUID?
    fun getSiteId(): UUID?
    fun getRegisterId(): UUID?
    fun getComboId(): UUID?
    fun getVoucherId(): UUID?
    fun getPromotionId(): UUID?
    fun getMemberCardId(): UUID?
    fun getPricePolicyId(): UUID?
    fun getSerial(): String?
    fun getRefId(): UUID?
    fun getRefValue(): String?
}

interface RegisterPromotionService {
    var id: UUID?
    var programId: UUID?
    var serviceGroupId: UUID?
    var serviceId: UUID?
    var discountRate: Double?
    var discountValue: BigDecimal?
    var programCode: String?
}

interface RegisterPromotionTier {
    var id: UUID?
    var promotionId: UUID?
    var serviceGroupId: UUID?
    var fromItemIndex: Int?
    var toItemIndex: Int?
    var discountPercent: Double?
    var programCode: String?
}