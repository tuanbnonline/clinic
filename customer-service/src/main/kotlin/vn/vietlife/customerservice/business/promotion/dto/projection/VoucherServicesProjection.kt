package vn.vietlife.customerservice.business.promotion.dto.projection

import java.util.*

interface VoucherServicesProjection {
    fun getId(): UUID?
    fun getVoucherCode(): String?
    fun getServiceId(): UUID?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
}