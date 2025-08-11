package vn.vietlife.outpatientservice.business.lis.cytology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.CytologyServiceTestResult
import java.util.Optional

@Repository
interface CytologyServiceTestResultRepository : JpaRepository<CytologyServiceTestResult, Long> {
    fun findByResultHeaderIdAndServiceId(resultHeaderId: Long, serviceId: Long): Optional<CytologyServiceTestResult>
    fun findAllByResultHeaderId(id: Long): List<CytologyServiceTestResult>
}