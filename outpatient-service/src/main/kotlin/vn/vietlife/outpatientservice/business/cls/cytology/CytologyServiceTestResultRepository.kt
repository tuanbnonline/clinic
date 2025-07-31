package vn.vietlife.outpatientservice.business.cls.cytology

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.CytologyServiceTestResult
import java.util.Optional

@Repository
interface CytologyServiceTestResultRepository : JpaRepository<CytologyServiceTestResult, Long> {
    fun findByServiceHeaderIdAndServiceId(serviceHeaderId: Long, serviceId: Long): Optional<CytologyServiceTestResult>
    fun findAllByServiceHeaderId(id: Long): List<CytologyServiceTestResult>
}