package vn.vietlife.outpatientservice.business.lis.prenatal_screening

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.CytologyServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.TripleServiceTestResult
import java.util.*

@Repository
interface TripleServiceTestResultRepository : JpaRepository<TripleServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): Optional<TripleServiceTestResult>
    fun findAllByResultHeaderId(id: UUID): List<TripleServiceTestResult>
}