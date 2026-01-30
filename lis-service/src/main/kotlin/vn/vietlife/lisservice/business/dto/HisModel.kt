package vn.vietlife.lisservice.business.dto

import vn.vietlife.lisservice.business.entity.Order
import vn.vietlife.lisservice.business.entity.OrderDetail
import vn.vietlife.lisservice.business.entity.Specimen
import vn.vietlife.lisservice.business.entity.SpecimenTest


class HisModel {
    var order: Order? = null
    var orderDetails: List<OrderDetail>? = null
    var specimens: List<Specimen>? = null
    var specimenTests: List<SpecimenTest>? = null
}
