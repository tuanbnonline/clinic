package vn.vietlife.outpatientservice.business.cls.pathology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ClsPathologyServiceTestResult
import java.util.*

@Repository
interface ClsPathologyServiceTestRepository : JpaRepository<ClsPathologyServiceTestResult, Long> {
    fun findDetailByServiceHeaderId(serviceHeaderId: Long): Optional<ClsPathologyServiceTestResult>
}