package vn.vietlife.adminservice.business.category.dto.response

import java.math.BigDecimal

interface ServiceAdditionalFeeProjection {
    fun getStep(): Int?
    fun getAdditionalFee(): BigDecimal?
}