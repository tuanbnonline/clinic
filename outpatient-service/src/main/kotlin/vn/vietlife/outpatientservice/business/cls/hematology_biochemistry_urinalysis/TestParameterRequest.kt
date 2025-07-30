package vn.vietlife.outpatientservice.business.cls.hematology_biochemistry_urinalysis

import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultTestStatus

class TestParameterRequest(
    val testIds: List<Long>,
    val status: ServiceResultTestStatus
)