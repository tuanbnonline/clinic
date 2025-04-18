package vn.vietlife.registerservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.registerservice.business.register.dto.OutpatientVisitDTO
import vn.vietlife.registerservice.business.register.entity.RegisterServiceEntity

interface RegisterServiceRepository : JpaRepository<RegisterServiceEntity, Long> {
    @Query(
        """
        SELECT new vn.vietlife.registerservice.business.register.dto.OutpatientVisitDTO(p, r, rs) FROM RegisterServiceEntity rs
        JOIN PatientEntity p ON rs.patientId = p.id
        JOIN RegisterEntity r ON rs.registerId = r.id
    """
    )
    fun search(): List<OutpatientVisitDTO>
}