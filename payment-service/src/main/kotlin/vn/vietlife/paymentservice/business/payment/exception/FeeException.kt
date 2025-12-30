package vn.vietlife.paymentservice.business.payment.exception

import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class FeeException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data, Fee::class.java)

class FeeNotFoundException(code: String, message: String, data: Any? = null) :
    FeeException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_NOT_FOUND
}

//class VoucherDuplicatedException(code: String, message: String, data: Any? = null) :
//    VoucherException(code, message, data) {
//    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
//}
//
//class VoucherNotNewException(code: String, message: String, data: Any? = null) : VoucherException(code, message, data) {
//    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
//}
//
//class VoucherNotValidException(code: String, message: String, data: Any? = null) :
//    VoucherException(code, message, data) {
//    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_PRECONDITION_FAILED
//}
//
//class VoucherCannotIssueException(code: String, message: String, data: Any? = null) :
//    VoucherException(code, message, data) {
//    override fun getResponseCode(): ResponseCode = ResponseCode.CUSTOMER_FORBIDDEN
//}