package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import vn.vietlife.utils.exception.ErrorCode

@Entity
@Table(name = "stock_forecasting_total_dt")
@ErrorCode("SFC")
class StockForecastingTotalDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var forecastingTotalId: Long? = null,
    var pharmaId: Long? = null,
    var quantity: Long? = null,
    var quantityApproved: Long? = null,
    var unitId: Long? = null,
) {
}