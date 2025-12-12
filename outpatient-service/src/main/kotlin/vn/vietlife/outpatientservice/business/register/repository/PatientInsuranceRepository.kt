package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.register.entity.PatientInsuranceEntity
import java.util.*

interface PatientInsuranceRepository : JpaRepository<PatientInsuranceEntity, UUID> {
    fun findFirstByRegisterId(registerId: UUID): PatientInsuranceEntity?
    fun findAllByPatientIdOrderByCreatedAtDesc(patientId: UUID): MutableList<PatientInsuranceEntity>

    fun findByPatientIdAndRegisterId(patientId: UUID?, registerId: UUID?): PatientInsuranceEntity?
}