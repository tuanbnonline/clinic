package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingDetailResponse
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail

interface StockForecastingDetailRepository : JpaRepository<StockForecastingDetail, Long> {

    @Query(
        """
        select new vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingDetailResponse(sfd)
        from StockForecastingDetail sfd
        where sfd.stockForecastingId = :stockForecastingId
    """
    )
    fun findAllDetailByStockForecastingId(stockForecastingId: Long): MutableList<StockForecastingDetailResponse>
}