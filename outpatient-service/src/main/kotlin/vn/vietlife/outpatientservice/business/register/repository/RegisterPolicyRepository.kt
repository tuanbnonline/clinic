package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity

interface RegisterPolicyRepository : JpaRepository<RegisterPolicyEntity, Long> {
    fun deleteAllByRegisterId(registerId: Long)
    fun findAllByRegisterId(registerId: Long): MutableList<RegisterPolicyEntity>
}