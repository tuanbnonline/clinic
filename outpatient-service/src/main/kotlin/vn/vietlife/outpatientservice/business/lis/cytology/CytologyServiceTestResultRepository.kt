package vn.vietlife.outpatientservice.business.lis.cytology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.CytologyServiceTestResult
import java.util.*

@Repository
interface CytologyServiceTestResultRepository : JpaRepository<CytologyServiceTestResult, UUID> {
    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): Optional<CytologyServiceTestResult>
    fun findAllByResultHeaderId(id: UUID): List<CytologyServiceTestResult>
}