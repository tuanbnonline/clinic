package vn.vietlife.outpatientservice.business.register.dto.response

interface ServiceRequestProjection {
    fun getRegisterOrderId(): Long?
    fun getRegisterOrderCode(): String?

}