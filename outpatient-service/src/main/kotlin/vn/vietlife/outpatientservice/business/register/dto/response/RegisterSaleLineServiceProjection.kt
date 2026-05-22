package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.util.UUID


interface RegisterSaleLineServiceProjection {

    fun getRegisterId(): UUID?
    fun getServiceGroupId(): UUID?
    fun getServiceId(): UUID?
    fun getServiceGroupName(): String?
    fun getServiceName(): String?
    fun getRegisterDate(): LocalDate?
    fun getQuantity(): Long?
    fun getRevenue(): Double?
    fun getTotalQuantity(): Long?
    fun getTotalRevenue(): Double?
}
