package vn.vietlife.customerservice.business.promotion.dto.projection

import java.util.*

interface MembershipCardServicesProjection {
    fun getId(): UUID?
    fun getMembershipId(): UUID?
    fun getServiceId(): UUID?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
}