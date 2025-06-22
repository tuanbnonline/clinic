package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity

interface VitalSignRepository : JpaRepository<VitalSignEntity, Long> {
    fun findByRegisterIdAndIsDeletedFalseAndIsActiveTrue(registerId: Long): List<VitalSignEntity>
}