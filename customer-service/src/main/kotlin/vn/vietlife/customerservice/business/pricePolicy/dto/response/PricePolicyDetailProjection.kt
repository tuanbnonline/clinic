package vn.vietlife.customerservice.business.pricePolicy.dto.response

import java.util.*

interface PricePolicyDetailProjection {
    fun getId(): UUID?
    fun getPricePolicyId(): UUID?
    fun getServiceGroupId(): UUID?
    fun getServiceGroupName(): String?
    fun getServiceId(): UUID?
    fun getServiceName(): String?
    fun getValue(): Double?
}