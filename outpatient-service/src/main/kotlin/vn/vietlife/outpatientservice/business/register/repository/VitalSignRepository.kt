package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity
import java.util.*

interface VitalSignRepository : JpaRepository<VitalSignEntity, UUID> {
    @Query(
        """
        SELECT MAX(vs.version) FROM VitalSignEntity vs 
        WHERE vs.registerId = :registerId
    """
    )
    fun findLatestVersionByRegister(registerId: UUID): Int?

    @Query(
        """
        SELECT vs FROM VitalSignEntity vs 
        WHERE vs.registerId = :registerId AND vs.isDeleted = false AND vs.isActive = true 
        ORDER BY vs.version DESC LIMIT 1
    """
    )
    fun findLatestVitalSignByRegister(registerId: UUID): VitalSignEntity?

    @Query(
        """
        SELECT vs FROM VitalSignEntity vs 
        WHERE vs.patientId = :patientId
            AND vs.isDeleted = false AND vs.isActive = true 
        ORDER BY vs.version DESC
    """
    )
    fun findByPatient(patientId: UUID): List<VitalSignEntity>

    @Query(
        """
        SELECT vs FROM VitalSignEntity vs 
        WHERE vs.registerId = :registerId
            AND vs.isDeleted = false AND vs.isActive = true 
        ORDER BY vs.version DESC
    """
    )
    fun findByRegister(registerId: UUID): List<VitalSignEntity>

}