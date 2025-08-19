package vn.vietlife.pharmaservice.business.pharma.dto.excelObject

import vn.vietlife.pharmaservice.business.pharma.dto.response.stockIODetail.StockIODetailProjection
import java.math.BigDecimal
import java.util.*

data class StockIODetailGroupExcelObj(
    var pharmaId: UUID?,
    var pharmaCode: String?,
    var pharmaName: String?,
    var unitId: UUID?,
    var unitName: String?,
    var batchNumber: String?,
    var receiptCode: String?,
    var priceCost: BigDecimal?,
    var priceSell: BigDecimal?,
    var quantityBefore: Double?,
    var totalAmountBefore: BigDecimal?,
    var quantityIn: Double?,
    var totalAmountIn: BigDecimal?,
    var quantityOut: Double?,
    var totalAmountOut: BigDecimal?,
    var quantityAfter: Double?,
    var totalAmountAfter: BigDecimal?,
    var details: List<StockIODetailProjection>,
)