package vn.vietlife.pharmaservice.business.stockForecasting.entity

import jakarta.persistence.*
import vn.vietlife.utils.exception.ErrorCode

@Entity
@Table(name = "stock_forecasting_total")
@ErrorCode("SFT")
class StockForecastingTotal(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
) {
}