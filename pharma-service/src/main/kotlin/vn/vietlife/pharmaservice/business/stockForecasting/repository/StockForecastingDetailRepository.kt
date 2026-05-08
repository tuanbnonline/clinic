package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingDetailProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail
import java.util.*

interface StockForecastingDetailRepository : JpaRepository<StockForecastingDetail, UUID> {

    @Query(
        """
        select 
        sfd.id as id,
        sfd.stock_forecasting_id as stockForecastingId,
        sfd.pharma_id as pharmaId,
        sp.name as pharmaName,
        sp.code as pharmaCode,
        sfd.unit_id as unitId,
        unit.name as unitName,
        sfd.planning as planning,
        sfd.quantity as quantity,
        sfd.stock_amount as stockAmount,
        sfd.stock_base as stockBase,
        sfd.used_quantity as usedQuantity,
        sfd.quantity_approved as quantityApproved,
        sfd.created_at as createdAt,
        sfd.created_by as createdBy,
        sfd.last_updated_at as lastUpdatedAt,
        sfd.last_updated_by as lastUpdatedBy,
        sfd.latest_supplier as latestSupplier,
        supplier.name as latestSupplierName,
        sfd.latest_price as latestPrice,
        sfd.subjunctive_amount as subjunctiveAmount
        from hms.stock_forecasting_detail sfd
            left join system.sys_pharma sp on sfd.pharma_id = sp.id and sp.is_deleted = false
            left join system.sys_category unit on sfd.unit_id = unit.id and unit.is_deleted = false
            left join system.sys_supplier_general supplier on supplier.id = sfd.latest_supplier and supplier.is_deleted = false and supplier.is_active=true
        where sfd.stock_forecasting_id = :stockForecastingId
    """, nativeQuery = true
    )
    fun findAllDetailByStockForecastingId(stockForecastingId: UUID): MutableList<StockForecastingDetailProjection>


    fun deleteByIdNotInAndStockForecastingId(ids: Collection<UUID>, stockForecastingId: UUID)


    fun findByStockForecastingId(stockForecastingId: UUID): List<StockForecastingDetail>
    fun findByStockForecastingIdAndPharmaId(
        stockForecastingId: UUID,
        pharmaId: UUID
    ): StockForecastingDetail?
}