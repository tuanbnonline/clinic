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
                gender.name as genderName,
                relation.name as relationName
        from hms.patient_relatives pr
            left join system.sys_category gender on pr.gender = gender.id and gender.is_active = true and gender.is_deleted = false
            left join system.sys_category relation on pr.relation = relation.id and relation.is_active = true and relation.is_deleted = false
        where pr.is_active = true and pr.is_deleted = false
        and pr.patient_id = :patientId
    """, nativeQuery = true
    )
    fun findAllByPatientId(patientId: UUID): List<PatientRelativeProjection>


    fun findByPatientIdAndRelationAndIsActiveTrueAndIsDeletedFalse(
        patientId: UUID,
        relation: UUID
    ): List<PatientRelativesEntity>
}