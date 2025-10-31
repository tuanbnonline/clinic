package vn.vietlife.lisservice.business.lis.test_result.dto

import vn.vietlife.lisservice.business.lis.entity.*


class HisModel {
    var order: Order? = null
    var orderDetails: List<OrderDetail>? = null
    var specimen: Specimen? = null
    var specimenTests: List<SpecimenTest>? = null
}
