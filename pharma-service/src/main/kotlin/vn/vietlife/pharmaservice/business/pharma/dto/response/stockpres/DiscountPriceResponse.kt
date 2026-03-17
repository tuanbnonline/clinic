package vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres

data class DiscountPriceResponse(
    val discountRate: Double,
    val discountTier: Int? = null,
)
