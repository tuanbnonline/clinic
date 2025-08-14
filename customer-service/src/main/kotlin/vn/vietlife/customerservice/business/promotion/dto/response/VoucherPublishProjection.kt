package vn.vietlife.customerservice.business.promotion.dto.response

import java.time.LocalDate
import java.util.*

interface VoucherPublishProjection {
    fun getId(): UUID?
    fun getVoucherId(): UUID?
    fun getVersion(): Long?
    fun getQuantity(): Long?
    fun getDocNum(): String?
    fun getIssuedDate(): LocalDate?
    fun getIssuedEmp(): UUID?
    fun getIssuedEmpName(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
}