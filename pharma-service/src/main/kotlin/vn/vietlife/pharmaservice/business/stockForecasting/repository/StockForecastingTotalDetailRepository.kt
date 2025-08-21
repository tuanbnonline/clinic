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
            sfd.pharma_id AS pharmaId,
            p.code AS pharmaCode,
            p.name AS pharmaName,
            sfd.unit_id AS unitId,
            c.name AS unitName,
            sfd.quantity AS forecastQuantity,
            sfd.quantity_approved AS approveQuantity
        FROM hms.stock_forecasting_total_dt sfd
                 LEFT JOIN system.sys_pharma p ON sfd.pharma_id = p.id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category c ON sfd.unit_id = c.id AND p.is_deleted = false AND p.is_active = true
        WHERE sfd.forecasting_total_id = :forecastingTotalId
    """, nativeQuery = true
    )
    fun findAllByForecastingTotalId(forecastingTotalId: UUID): List<SummaryPharmaProjection>

    fun deleteAllByForecastingTotalId(forecastingTotalId: UUID): List<StockForecastingTotalDetail>
}