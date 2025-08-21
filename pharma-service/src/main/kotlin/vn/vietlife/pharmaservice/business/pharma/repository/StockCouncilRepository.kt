package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import java.util.*

interface StockCouncilRepository : JpaRepository<StockCouncil, UUID> {
    fun deleteAllByPsdId(psdId: UUID)
    fun findAllByPsdId(psdId: UUID): MutableList<StockCouncil>
}