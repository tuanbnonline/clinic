package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.register.entity.PatientRelativesEntity

interface PatientRelativesRepository : JpaRepository<PatientRelativesEntity, Long> {
    fun findFirstByPatientId(patientId: Long): PatientRelativesEntity?
}