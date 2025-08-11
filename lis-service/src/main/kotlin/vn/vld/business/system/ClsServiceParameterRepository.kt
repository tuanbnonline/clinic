package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.business.system.entity.ClsServiceParameter

@Repository
interface ClsServiceParameterRepository : JpaRepository<ClsServiceParameter, Long>{
    fun findAllByServiceIdIn(serviceIds: Collection<Long>): List<ClsServiceParameter>
}