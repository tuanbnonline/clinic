package vn.vietlife.outpatientservice.business.cls.dto

class ServiceTestResultRequest(
    val testId: Int,
    val serviceCode: String,
    val parameterCode: String,
    val resultValue: String,
)