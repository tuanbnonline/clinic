package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil

interface StockCouncilRepository : JpaRepository<StockCouncil, Long> {
    fun deleteAllByPsdId(psdId: Long)
    fun findAllByPsdId(psdId: Long): MutableList<StockCouncil>
}