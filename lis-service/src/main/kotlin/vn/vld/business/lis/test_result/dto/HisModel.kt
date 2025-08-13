package vn.vld.business.lis.test_result.dto

import vn.vld.business.lis.entity.Order
import vn.vld.business.lis.entity.OrderDetail
import vn.vld.business.lis.entity.Specimen
import vn.vld.business.lis.entity.SpecimenTest

class HisModel {
    var orders: List<Order>? = null
    var orderDetails: List<OrderDetail>? = null
    var specimens: List<Specimen>? = null
    var specimenTests: List<SpecimenTest>? = null
}
