package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.util.UUID


interface RegisterSaleLineProjection {

    fun getId(): UUID?

    fun getSiteName(): String?

    fun getRegisterCode(): String?

    fun getExamCode(): String?

    fun getCustomerName(): String?

    fun getCustomerDateOfBirth(): LocalDate?

    fun getRegisterAddress(): String?

    fun getRegisterDate(): LocalDate?

    fun getRequestTypeName(): String?

    fun getDoctorName(): String?
}
