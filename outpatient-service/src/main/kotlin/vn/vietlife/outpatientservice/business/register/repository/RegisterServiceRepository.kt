package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.OutpatientVisitDTO

interface RegisterServiceRepository :
    JpaRepository<vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity, Long> {
    @Query(
        """
        SELECT new vn.vietlife.outpatientservice.business.register.dto.OutpatientVisitDTO(p, r, rs) FROM RegisterServiceEntity rs
        JOIN PatientEntity p ON rs.patientId = p.id
        JOIN RegisterEntity r ON rs.registerId = r.id
    """
    )
    fun search(): List<OutpatientVisitDTO>
}