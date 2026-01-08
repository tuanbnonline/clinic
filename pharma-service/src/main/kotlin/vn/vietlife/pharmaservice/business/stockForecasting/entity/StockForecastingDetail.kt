package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(schema = "hms", name = "stock_forecasting_detail")
@ErrorCode("SFD")
class StockForecastingDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var stockForecastingId: UUID? = null,
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var planning: Double? = null,
    var quantity: Double? = null,
    var stockAmount: Double? = null,
    var stockBase: Double? = null,
    var usedQuantity: Double? = null,
    var quantityApproved: Double? = null,

    var lastestSupplier: UUID? = null,
    var lastestPrice: Double? = null,
    var subjunctiveAmount: Double? = null,

    ) : BaseEntity()