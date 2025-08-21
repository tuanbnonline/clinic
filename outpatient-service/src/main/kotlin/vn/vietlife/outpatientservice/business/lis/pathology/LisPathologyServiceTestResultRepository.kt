package vn.vietlife.outpatientservice.business.lis.pathology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.PathologyServiceTestResult
import java.util.*

@Repository
interface LisPathologyServiceTestResultRepository : JpaRepository<PathologyServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): Optional<PathologyServiceTestResult>

    fun findAllByResultHeaderId(resultHeaderId: UUID): List<PathologyServiceTestResult>

    fun findAllByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): Optional<PathologyServiceTestResult>
}