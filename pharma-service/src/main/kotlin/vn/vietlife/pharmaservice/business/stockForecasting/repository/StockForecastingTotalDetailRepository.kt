package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotalDetail

interface StockForecastingTotalDetailRepository : JpaRepository<StockForecastingTotalDetail, Long> {
}