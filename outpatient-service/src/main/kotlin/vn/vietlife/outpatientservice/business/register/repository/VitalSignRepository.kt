package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity
import java.util.*

interface VitalSignRepository : JpaRepository<VitalSignEntity, UUID> {
    @Query(
        """
        SELECT MAX(vs.version) FROM VitalSignEntity vs 
        WHERE vs.registerId = :registerId AND vs.patientId = :patientId
    """
    )
    fun findLatestVersionByRegisterAndPatient(registerId: UUID, patientId: UUID): Int?

    @Query(
        """
        SELECT vs FROM VitalSignEntity vs 
        WHERE vs.registerId = :registerId AND vs.patientId = :patientId
            AND vs.isDeleted = false AND vs.isActive = true 
        ORDER BY vs.version DESC LIMIT 1
    """
    )
    fun findLatestVitalSignByRegisterAndPatient(registerId: UUID, patientId: UUID): VitalSignEntity?

    @Query(
        """
        SELECT vs FROM VitalSignEntity vs 
        WHERE vs.patientId = :patientId
            AND vs.isDeleted = false AND vs.isActive = true 
        ORDER BY vs.version DESC
    """
    )
    fun findByPatient(patientId: UUID): List<VitalSignEntity>

}