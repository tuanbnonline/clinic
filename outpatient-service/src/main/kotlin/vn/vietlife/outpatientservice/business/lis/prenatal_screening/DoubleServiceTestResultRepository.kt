package vn.vietlife.outpatientservice.business.lis.prenatal_screening

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.prenatal_screening.DoubleServiceTestResult
import java.util.*

@Repository
interface DoubleServiceTestResultRepository : JpaRepository<DoubleServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): Optional<DoubleServiceTestResult>
    fun findAllByResultHeaderId(id: UUID): List<DoubleServiceTestResult>
}

