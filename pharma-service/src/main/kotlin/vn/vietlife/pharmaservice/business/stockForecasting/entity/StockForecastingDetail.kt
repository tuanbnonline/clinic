package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode

@Entity
@Table(name = "stock_forecasting_detail")
@ErrorCode("SFD")
class StockForecastingDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var stockForecastingId: Long? = null,
    var pharmaId: Long? = null,
    var unitId: Long? = null,
    var planning: Int? = null,
    var quantity: Int? = null,
    var stockAmount: Int? = null,
    var stockBase: Int? = null,
    var usedQuantity: Int? = null,
    var quantityApproved: Int? = null,

    ) : BaseEntity() {
}