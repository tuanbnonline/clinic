package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharmaStockDoc
import java.util.*

interface FeePharmaStockDocRepository : JpaRepository<FeePharmaStockDoc, UUID> {
    fun findFirstByStockDocId(stockDocId: UUID): FeePharmaStockDoc?
}