package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingResponse
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting

interface StockForecastingRepository : JpaRepository<StockForecasting, Long> {
    @Query(
        """
        select new vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingResponse(sf)
        from StockForecasting sf
        where sf.isDeleted = false
        and (coalesce(:#{#search.storageId},null) is null or sf.storageOrder = :#{#search.storageId})
        and (coalesce(:#{#search.pharmaType},null) is null or sf.pharmaType = :#{#search.pharmaType})
        and (coalesce(:#{#search.fromDateTime},null) is null 
            or ( :#{#search.fromDate} <= sf.date and :#{#search.fromTime} <= sf.time)
        )
        and (coalesce(:#{#search.toDateTime},null) is null 
            or ( :#{#search.toDate} >= sf.date and :#{#search.toTime} >= sf.time)
        )
        and (coalesce(:#{#search.fromApproveDateTime},null) is null 
            or ( :#{#search.fromApproveDate} <= sf.approveDate and :#{#search.fromApproveTime} <= sf.approveTime)
        )
        and (coalesce(:#{#search.toDateTime},null) is null 
            or ( :#{#search.toApproveDate} >= sf.approveDate and :#{#search.toApproveTime} >= sf.approveTime)
        )
        and (coalesce(:#{#search.isActive},null) is null or sf.isActive = :#{#search.isActive})
        and (coalesce(:#{#search.code},null) is null or lower(sf.code) like concat('%',lower(:#{#search.code}),'%'))

    """
    )
    fun search(search: SearchForecastingRequest, pageable: Pageable): Page<StockForecastingResponse>
    fun findFirstByIdAndIsDeleted(id: Long, isDeleted: Boolean = false): StockForecasting?
}