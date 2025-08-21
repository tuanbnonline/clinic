package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.entity.StockPeriod
import java.util.*

interface StockPeriodRepository : JpaRepository<StockPeriod, UUID> {
    @Query(
        """
        SELECT sp
        FROM StockPeriod sp
        WHERE 
        (
            sp.year > :currentYear 
            OR (
                sp.year = :currentYear AND sp.quarter >= :currentQuarter
            )
            OR (
                sp.year = :currentYear AND sp.month >= :currentMonth
            )
        )
    """
    )
    fun findStockPeriod(currentYear: Int, currentQuarter: Int, currentMonth: Int): List<StockPeriod>
}