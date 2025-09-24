package vn.vietlife.outpatientservice.business.lis.prenatal_screening

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.CytologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.RiskTestResult
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.TripleServiceTestResult
import java.util.*

@Repository
interface RiskTestResultRepository : JpaRepository<RiskTestResult, UUID> {
    fun findAllByTripleDoubleTestId(tripleDoubleTestId: UUID): List<RiskTestResult>

    @Modifying
    @Query("UPDATE RiskTestResult SET isDeleted = TRUE WHERE tripleDoubleTestId=:tripleDoubleTestId")
    fun softDeleteAllByTripleDoubleTestId(tripleDoubleTestId: UUID)
}