package vn.vietlife.customerservice.business.promotion.dto.projection

import java.time.LocalDate
import java.util.*

interface MembershipSerialProjection {
    fun getId(): UUID?
    fun getSerial(): String?
    fun getMembershipId(): UUID?
    fun getMembershipCode(): String?
    fun getMembershipPublishId(): UUID?
    fun getCustomerName(): String?
    fun getCustomerCode(): String?
    fun getCustomerPhone(): String?
    fun getIssueDate(): LocalDate?
    fun getDocNum(): String?
    fun getVersion(): Int?
    fun getIsMain(): Boolean?
    fun getRelationName(): String?
}