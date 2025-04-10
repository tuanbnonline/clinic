package vn.vietlife.registerservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.registerservice.business.register.entity.PatientRelatives

interface PatientRelativesRepository : JpaRepository<PatientRelatives, Long> {
}