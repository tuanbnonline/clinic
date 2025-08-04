package vn.vietlife.customerservice.business.promotion.dto.projection

import java.time.LocalDate

interface MembershipSerialProjection {
    fun getId(): Long?
    fun getSerial(): String?
    fun getMembershipId(): Long?
    fun getMembershipPublishId(): Long?
    fun getCustomerName(): String?
    fun getCustomerCode(): String?
    fun getCustomerPhone(): String?
    fun getIssueDate(): LocalDate?
    fun getDocNum(): String?
    fun getVersion(): Int?

}