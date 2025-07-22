package vn.vietlife.outpatientservice.business.register.dto.labtest

class ServiceTestResultRequest(
    val testId: Int,
    val serviceCode: String,
    val parameterCode: String,
    val resultValue: String,
)