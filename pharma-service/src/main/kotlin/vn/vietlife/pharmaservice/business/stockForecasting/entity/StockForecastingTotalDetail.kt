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
) {
}