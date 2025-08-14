package vn.vietlife.customerservice.business.promotion.dto.response

import java.time.LocalDate
import java.util.*

interface MembershipCardPublishProjection {
    fun getId(): UUID?
    fun getMembershipCardId(): UUID?
    fun getVersion(): Long?
    fun getQuantity(): Long?
    fun getDocNum(): String?
    fun getIssuedDate(): LocalDate?
    fun getIssuedEmp(): Long?
    fun getIssuedEmpName(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
}