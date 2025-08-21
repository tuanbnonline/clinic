package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.SummaryPharmaProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotalDetail
import java.util.*

interface StockForecastingTotalDetailRepository : JpaRepository<StockForecastingTotalDetail, UUID> {

    @Query(
        """
        select
            sfd.pharma_id as pharmaId,
            p.code as pharmaCode,
            p.name as pharmaName,
            sfd.unit_id as unitId,
            c.name as unitName,
            sfd.quantity as forecastQuantity,
            sfd.quantity_approved as approveQuantity
        from hms.stock_forecasting_total_dt sfd
                 left join system.sys_pharma p on sfd.pharma_id = p.id and p.is_deleted = false and p.is_active = true
                 left join system.sys_category c on sfd.unit_id = c.id and p.is_deleted = false and p.is_active = true
        where sfd.forecasting_total_id = :forecastingTotalId
    """, nativeQuery = true
    )
    fun findAllByForecastingTotalId(forecastingTotalId: UUID): List<SummaryPharmaProjection>

    fun deleteAllByForecastingTotalId(forecastingTotalId: UUID): List<StockForecastingTotalDetail>
}