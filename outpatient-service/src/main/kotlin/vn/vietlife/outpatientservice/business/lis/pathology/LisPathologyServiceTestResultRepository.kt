package vn.vietlife.outpatientservice.business.lis.pathology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.PathologyServiceTestResult
import java.util.*

@Repository
interface LisPathologyServiceTestResultRepository : JpaRepository<PathologyServiceTestResult, Long> {
    fun findByResultHeaderIdAndServiceId(
        resultHeaderId: Long,
        serviceId: Long
    ): Optional<PathologyServiceTestResult>

    fun findAllByResultHeaderId(resultHeaderId: Long): List<PathologyServiceTestResult>

    fun findAllByResultHeaderIdAndServiceId(
        resultHeaderId: Long,
        serviceId: Long
    ): Optional<PathologyServiceTestResult>
}