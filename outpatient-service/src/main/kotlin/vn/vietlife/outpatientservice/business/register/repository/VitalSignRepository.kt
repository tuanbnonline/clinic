package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity

interface VitalSignRepository : JpaRepository<VitalSignEntity, Long> {
    @Query(
        """
        SELECT MAX(vs.version) FROM VitalSignEntity vs 
        WHERE vs.registerId = :registerId AND vs.patientId = :patientId
    """
    )
    fun findLatestVersionByRegisterAndPatient(registerId: Long, patientId: Long): Int?

    @Query(
        """
        SELECT vs FROM VitalSignEntity vs 
        WHERE vs.registerId = :registerId AND vs.patientId = :patientId
            AND vs.isDeleted = false AND vs.isActive = true 
        ORDER BY vs.version DESC LIMIT 1
    """
    )
    fun findLatestVitalSignByRegisterAndPatient(registerId: Long, patientId: Long): VitalSignEntity?

    @Query(
        """
        SELECT vs FROM VitalSignEntity vs 
        WHERE vs.patientId = :patientId
            AND vs.isDeleted = false AND vs.isActive = true 
        ORDER BY vs.version DESC
    """
    )
    fun findByPatient(patientId: Long): List<VitalSignEntity>

}