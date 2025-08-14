package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(name = "stock_forecasting_total_dt")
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
) {
}