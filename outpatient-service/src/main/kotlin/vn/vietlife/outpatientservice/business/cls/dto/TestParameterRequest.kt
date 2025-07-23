package vn.vietlife.outpatientservice.business.cls.dto

import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultTestStatus

class TestParameterRequest(
    val testIds: List<Long>,
    val status: ClsServiceResultTestStatus
)