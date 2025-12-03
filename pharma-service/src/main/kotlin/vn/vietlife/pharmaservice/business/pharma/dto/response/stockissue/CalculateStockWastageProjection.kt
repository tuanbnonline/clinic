package vn.vietlife.pharmaservice.business.pharma.dto.response.stockissue

import java.util.*

interface CalculateStockWastageProjection {

    var pharmaId: UUID?
    var pharmaName: String?
    var unitId: UUID?
    var unitName: String?
    var requestQuantity: Double?
    var stockAmount: Double?
}
