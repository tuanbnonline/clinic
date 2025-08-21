package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingDetailProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail
import java.util.*

interface StockForecastingDetailRepository : JpaRepository<StockForecastingDetail, UUID> {

    @Query(
        """
        SELECT 
        sfd.id AS id,
        sfd.stock_forecasting_id AS stockForecastingId,
        sfd.pharma_id AS pharmaId,
        sp.name AS pharmaName,
        sfd.unit_id AS unitId,
        unit.name AS unitName,
        sfd.planning AS planning,
        sfd.quantity AS quantity,
        sfd.stock_amount AS stockAmount,
        sfd.stock_base AS stockBase,
        sfd.used_quantity AS usedQuantity,
        sfd.quantity_approved AS quantityApproved,
        sfd.created_at AS createdAt,
        sfd.created_by AS createdBy,
        sfd.last_updated_at AS lastUpdatedAt,
        sfd.last_updated_by AS lastUpdatedBy
        FROM hms.stock_forecasting_detail sfd
            LEFT JOIN system.sys_pharma sp ON sfd.pharma_id = sp.id AND sp.is_deleted = false
            LEFT JOIN system.sys_category unit ON sfd.unit_id = unit.id AND unit.is_deleted = false
        WHERE sfd.stock_forecasting_id = :stockForecastingId
    """, nativeQuery = true
    )
    fun findAllDetailByStockForecastingId(stockForecastingId: UUID): MutableList<StockForecastingDetailProjection>


    fun deleteByIdNotInAndStockForecastingId(ids: Collection<UUID>, stockForecastingId: UUID)
}