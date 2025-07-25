package vn.vietlife.outpatientservice.business.cls.microbiology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ClsCytologyServiceTestResult
import java.util.Optional

@Repository
interface ClsMicrobiologyServiceTestRepository : JpaRepository<ClsCytologyServiceTestResult, Long> {
    fun findDetailByServiceHeaderId(serviceHeaderId: Long): Optional<ClsCytologyServiceTestResult>
}