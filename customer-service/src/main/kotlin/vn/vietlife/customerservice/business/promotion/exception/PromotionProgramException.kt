package vn.vietlife.customerservice.business.promotion.exception

import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException

open class PromotionProgramException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)

class PromotionProgramNotFoundException(code: String, message: String, data: Any? = null) :
    PromotionProgramException(code, message, data),
    NotFoundException