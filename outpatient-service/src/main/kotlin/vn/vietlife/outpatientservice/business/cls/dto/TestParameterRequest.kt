package vn.vietlife.outpatientservice.business.cls.dto

import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultTestStatus

class TestParameterRequest(
    val testIds: List<Long>,
    val status: ServiceResultTestStatus
)