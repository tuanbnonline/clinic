package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(schema = "hms", name = "stock_forecasting_total_dt")
@ErrorCode("SFC")
class StockForecastingTotalDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var forecastingTotalId: UUID? = null,
    var pharmaId: UUID? = null,
    var quantity: Long? = null,
    var quantityApproved: Long? = null,
    var unitId: UUID? = null,
)