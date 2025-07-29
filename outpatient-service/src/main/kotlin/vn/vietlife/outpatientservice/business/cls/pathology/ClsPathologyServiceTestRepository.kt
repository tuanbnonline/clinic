package vn.vietlife.outpatientservice.business.cls.pathology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.PathologyServiceTestResult
import java.util.*

@Repository
interface ClsPathologyServiceTestRepository : JpaRepository<PathologyServiceTestResult, Long> {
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