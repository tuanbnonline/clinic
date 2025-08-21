package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharmaDetail
import java.util.*

interface FeePharmaDetailRepository : JpaRepository<FeePharmaDetail, UUID> {
    fun deleteAllByFeeId(feeId: UUID)
}