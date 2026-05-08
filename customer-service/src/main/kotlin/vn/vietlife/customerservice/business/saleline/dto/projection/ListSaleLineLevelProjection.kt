package vn.vietlife.customerservice.business.saleline.dto.projection

import java.util.UUID

interface ListSaleLineLevelProjection {

    fun getId(): UUID?

    fun getLevel(): Int?

}