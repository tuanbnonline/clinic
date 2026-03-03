package vn.vietlife.paymentservice.business.workingshiftcash.exception

import vn.vietlife.paymentservice.business.workingshiftcash.entity.WorkingShiftCash
import vn.vietlife.utils.exception.AppException
import java.util.UUID

open class WorkingShiftCashException(code: String, message: String, data: Any?, clazz: Class<*> = WorkingShiftCash::class.java) :
    AppException(code, message, data, clazz)

class WorkingShiftCashNotFoundException(id: UUID): WorkingShiftCashException(
    code = "WORKING_SHIFT_CASH_NOT_FOUND",
    message = "Ca làm việc không có: id = $id",
    data = mapOf("id" to id)
)

class WorkingShiftCashIsClosedException(id: UUID): WorkingShiftCashException(
    code = "WORKING_SHIFT_CASH_IS_CLOSED",
    message = "Ca làm việc đã đóng: id = $id",
    data = mapOf("id" to id)
)