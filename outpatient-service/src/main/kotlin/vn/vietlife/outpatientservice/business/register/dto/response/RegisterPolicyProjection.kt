package vn.vietlife.outpatientservice.business.register.dto.response

interface RegisterPolicyProjection {
    fun getId(): Long?
    fun getSiteId(): Long?
    fun getRegisterId(): Long?
    fun getComboId(): Long?
    fun getVoucherId(): Long?
    fun getPromotionId(): Long?
    fun getMemberCardId(): Long?
    fun getPricePolicyId(): Long?
    fun getSerial(): String?
}