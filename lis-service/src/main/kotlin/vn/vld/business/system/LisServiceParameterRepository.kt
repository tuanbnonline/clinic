package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.system.LisServiceParameter

@Repository
interface LisServiceParameterRepository : JpaRepository<LisServiceParameter, Long>{
    fun findAllByServiceIdInAndIsDeletedFalse(serviceIds: Collection<Long>): List<LisServiceParameter>
}