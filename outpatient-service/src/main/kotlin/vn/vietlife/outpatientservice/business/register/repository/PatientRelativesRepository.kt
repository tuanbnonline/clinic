package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.projection.PatientRelativeProjection
import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity
import java.util.*

interface PatientRelativesRepository : JpaRepository<PatientRelativesEntity, UUID> {
    fun findFirstByPatientId(patientId: UUID): PatientRelativesEntity?

    fun findByIdAndIsActiveAndIsDeleted(
        relativeId: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): PatientRelativesEntity?

    @Query(
        """
        select  pr.*,
                gender.name AS genderName,
                relation.name AS relationName
        FROM hms.patient_relatives pr
            LEFT JOIN system.sys_category gender ON pr.gender = gender.id AND gender.is_active = true AND gender.is_deleted = false
            LEFT JOIN system.sys_category relation ON pr.relation = relation.id AND relation.is_active = true AND relation.is_deleted = false
        WHERE pr.is_active = true AND pr.is_deleted = false
        AND pr.patient_id = :patientId
    """, nativeQuery = true
    )
    fun findAllByPatientId(patientId: UUID): List<PatientRelativeProjection>


    fun findByPatientIdAndRelationAndIsActiveTrueAndIsDeletedFalse(
        patientId: UUID,
        relation: UUID
    ): List<PatientRelativesEntity>
}