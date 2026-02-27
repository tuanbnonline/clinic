package vn.vietlife.paymentservice.business.workingshiftcash.dto.response

import vn.vietlife.core.constant.payment.WorkingShiftCashStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

interface WorkingShiftCashProjection {
    fun getId(): UUID?
    fun getStatus(): WorkingShiftCashStatus?
    fun getShiftCode(): String?
    fun getOpenedAt(): LocalDateTime?
    fun getOpenedBy(): String?
    fun getClosedAt(): LocalDateTime?
    fun getClosedBy(): String?
    fun getOpeningCash(): BigDecimal?
    fun getExpectedCash(): BigDecimal?
    fun getWithdrawnCash(): BigDecimal?
    fun getRemainingCash(): BigDecimal?
    fun getActualCash(): BigDecimal?
    fun getOfficialCash(): BigDecimal?
    fun getDifference(): BigDecimal?
}