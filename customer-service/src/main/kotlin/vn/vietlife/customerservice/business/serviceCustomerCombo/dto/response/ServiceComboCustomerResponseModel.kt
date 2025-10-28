package vn.vietlife.customerservice.business.servicecustomercombo.dto.response

import java.math.BigDecimal
import java.util.*

interface ServiceComboCustomerAmount {
    var id: UUID?
    var priceCell: BigDecimal?
    var priceBase: BigDecimal?
}