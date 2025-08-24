package vn.vietlife.outpatientservice.business.register.dto.response

import java.util.*

interface ServiceRequestProjection {
    fun getRegisterOrderId(): UUID?
    fun getRegisterOrderCode(): String?

}