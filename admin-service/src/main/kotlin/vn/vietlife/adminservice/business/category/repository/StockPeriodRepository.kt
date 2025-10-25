package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchStockPeriodRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.StockPeriodProjection
import vn.vietlife.adminservice.business.category.entity.StockPeriod
import vn.vietlife.utils.constant.FeeStatus
import java.util.*

interface StockPeriodRepository : JpaRepository<StockPeriod, UUID> {
    @Query(
        """
        select sp
        from StockPeriod sp
        where 
        (
            sp.year > :currentYear 
            or (
                sp.year = :currentYear and sp.quarter >= :currentQuarter
            )
            or (
                sp.year = :currentYear and sp.month >= :currentMonth
            )
        )
    """
    )
    fun findStockPeriod(currentYear: Int, currentQuarter: Int, currentMonth: Int): List<StockPeriod>

    @Query(
        """
            SELECT 
                ssp.id AS id,
                ssp.value AS value,
                ssp.name AS name,
                ssp.type AS type,
                ssp.start_date AS startDate,
                ssp.end_date AS endDate
            FROM system.sys_stock_period ssp
            WHERE (coalesce(:#{#searchParam.value},null) is null or ssp.value ILIKE CONCAT('%', lower(:#{#searchParam.value}), '%'))
              AND (coalesce(:#{#searchParam.name},null) is null or ssp.name ILIKE CONCAT('%', lower(:#{#searchParam.name}), '%'))
              AND (coalesce(:#{#searchParam.type},null) is null or ssp.type = :#{#searchParam.type?.name()})
              AND (coalesce(:#{#searchParam.startDate},null) is null or ssp.start_date >= :#{#searchParam.startDate})
              AND (coalesce(:#{#searchParam.startDate},null) is null or ssp.start_date <= :#{#searchParam.endDate})
              AND (ssp.is_deleted is null or ssp.is_deleted = false)
              ORDER BY ssp.created_at DESC 
        """,
        nativeQuery = true
    )
    fun search(
        searchParam: SearchStockPeriodRequestDTO,
        pageable: Pageable
    ): Page<StockPeriodProjection>

    @Query(
        value = """
        SELECT MAX(CAST(SUBSTRING(ssp.value FROM 'K([0-9]+)$') AS INTEGER))
        FROM system.sys_stock_period ssp
        WHERE ssp.type = 'O'
        AND ssp.value LIKE :year || 'K%'
        AND (ssp.is_deleted IS NULL OR ssp.is_deleted = FALSE)
    """,
        nativeQuery = true
    )
    fun findLastNumberOfOtherValue(year: Int): Int?

    @Query(
        value = """
        SELECT COUNT(*) > 0
        FROM system.sys_stock_period ssp
        WHERE ssp.value = :value
          AND (ssp.is_deleted IS NULL OR ssp.is_deleted = FALSE)
    """,
        nativeQuery = true
    )
    fun existsByValue(value: String): Boolean

    @Query(
        value = """
        SELECT COUNT(*) > 0
        FROM system.sys_stock_period ssp
        WHERE ssp.value = :value
          AND (ssp.is_deleted IS NULL OR ssp.is_deleted = FALSE)
          AND (:id IS NULL OR ssp.id <> :id)
    """,
        nativeQuery = true
    )
    fun existsByValueAndNotId(value: String, id: UUID?): Boolean

    @Query(
        """
            SELECT 
                ssp.id AS id,
                ssp.value AS value,
                ssp.start_date AS startDate,
                ssp.end_date AS endDate
            FROM system.sys_stock_period ssp
            WHERE (ssp.is_deleted IS NULL OR ssp.is_deleted = false)
              AND ssp.start_date > NOW()
            ORDER BY ssp.created_at DESC
        """,
        nativeQuery = true
    )
    fun list(): List<StockPeriodProjection>

}