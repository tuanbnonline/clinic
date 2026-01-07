package vn.vietlife.customerservice.business.appointment.dto.response.projection

import com.fasterxml.jackson.annotation.JsonInclude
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