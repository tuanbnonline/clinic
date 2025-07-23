package vn.vietlife.outpatientservice.business.register.dto.labtest

import vn.vietlife.outpatientservice.business.register.entity.cls.ClsServiceResultTestStatus

class TestParameterRequest(
    val testIds: List<Long>,
    val status: ClsServiceResultTestStatus
)