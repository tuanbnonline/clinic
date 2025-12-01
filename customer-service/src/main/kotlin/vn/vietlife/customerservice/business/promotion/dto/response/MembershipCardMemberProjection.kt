package vn.vietlife.customerservice.business.promotion.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.LocalDate
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface MembershipCardMemberProjection {
    fun getId(): UUID? = null
    fun getMembershipCardSerialId(): UUID? = null
    fun getMembershipCardSerial(): String? = null
    fun getMembershipCard(): UUID? = null
    fun getMembershipCardPublish(): UUID? = null
    fun getCustomerId(): UUID? = null
    fun getIsMainCustomer(): Boolean? = false
    fun getRelationId(): UUID? = null
    fun getRelationName(): String? = null


    fun getCustomerFullName(): String?
    fun getCustomerCode(): String?
    fun getCustomerDateOfBirth(): LocalDate?
    fun getCustomerGenderName(): String?
    fun getCustomerPhoneNumber(): String?
    fun getCustomerAddress(): String?
    fun getCustomerFullAddress(): String?
    fun getCustomerEmail(): String?

}