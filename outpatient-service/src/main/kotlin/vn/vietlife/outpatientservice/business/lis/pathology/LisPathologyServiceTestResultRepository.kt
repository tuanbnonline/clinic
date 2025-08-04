package vn.vietlife.outpatientservice.business.lis.pathology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.PathologyServiceTestResult
import java.util.*

@Repository
interface LisPathologyServiceTestResultRepository : JpaRepository<PathologyServiceTestResult, Long> {
    fun findByServiceHeaderIdAndServiceId(
        serviceHeaderId: Long,
        serviceId: Long
    ): Optional<PathologyServiceTestResult>

    fun findAllByServiceHeaderId(serviceHeaderId: Long): List<PathologyServiceTestResult>

    fun findAllByServiceHeaderIdAndServiceId(
        serviceHeaderId: Long,
        serviceId: Long
    ): Optional<PathologyServiceTestResult>
}