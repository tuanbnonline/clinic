package vn.vietlife.business.lis.test_result.dto

import vn.vietlife.business.lis.entity.Order
import vn.vietlife.business.lis.entity.OrderDetail
import vn.vietlife.business.lis.entity.Specimen
import vn.vietlife.business.lis.entity.SpecimenTest

class HisModel {
    var orders: List<Order>? = null
    var orderDetails: List<OrderDetail>? = null
    var specimens: List<Specimen>? = null
    var specimenTests: List<SpecimenTest>? = null
}
