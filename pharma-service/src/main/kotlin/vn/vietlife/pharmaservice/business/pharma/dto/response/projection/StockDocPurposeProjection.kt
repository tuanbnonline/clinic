package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface StockDocPurposeProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
}