package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.entity.StockPeriod

interface StockPeriodRepository : JpaRepository<StockPeriod, Long> {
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
}