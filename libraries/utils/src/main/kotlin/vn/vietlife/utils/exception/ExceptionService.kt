package vn.vietlife.utils.exception

import org.springframework.stereotype.Component
import vn.vietlife.core.config.I18n

@Component
class ExceptionService(
    private val i18n: I18n
) {


    fun getMessage(ex: AppException): String {
        return i18n.getMessage(ex.message ?: "")
    }

    fun getCode(ex: AppException): String {
        return if (ex.clazz != null) {
            val annotation = ex.clazz.getAnnotation(ErrorCode::class.java)
            val code = annotation?.errorCode ?: ""
            ex.getResponseCode().code + ex.getResponseCode().httpStatus.value() + "-" + code
        } else {
            ex.getResponseCode().code + ex.getResponseCode().httpStatus.value()
        }
    }
}