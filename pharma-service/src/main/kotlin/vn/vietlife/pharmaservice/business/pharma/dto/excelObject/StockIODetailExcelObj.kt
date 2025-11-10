package vn.vietlife.pharmaservice.business.pharma.dto.excelObject

import vn.vietlife.pharmaservice.business.pharma.dto.response.stockiodetail.StockIODetailProjection
import java.math.BigDecimal
import java.util.*

data class StockIODetailGroupExcelObj(
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var unitId: UUID? = null,
    var unitName: String? = null,
    var batchNumber: String? = null,
    var receiptCode: String? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var quantityBefore: Double? = null,
    var totalAmountBefore: BigDecimal? = null,
    var quantityIn: Double? = null,
    var totalAmountIn: BigDecimal? = null,
    var quantityOut: Double? = null,
    var totalAmountOut: BigDecimal? = null,
    var quantityAfter: Double? = null,
    var totalAmountAfter: BigDecimal? = null,
    var details: List<StockIODetailProjection> = emptyList(),
)