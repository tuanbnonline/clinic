package vn.vietlife.outpatientservice.business.register.dto.response

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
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