package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.StockPeriod
import vn.vietlife.adminservice.business.category.repository.StockPeriodRepository
import java.time.LocalDate

@Service
@Transactional
class StockPeriodService(
    private val stockPeriodRepository: StockPeriodRepository
) {
    fun getStockPeriod(): List<StockPeriod> {
        val now = LocalDate.now()
        val currentYear = now.year
        val currentQuarter = (now.monthValue - 1) / 3 + 1
        val currentMonth = now.monthValue

        return stockPeriodRepository.findStockPeriod(currentYear, currentQuarter, currentMonth)
    }
}