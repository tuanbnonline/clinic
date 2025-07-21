package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.system.ServiceRefRange

@Repository
interface ServiceRefRangeRepository : JpaRepository<ServiceRefRange, Long> {
    fun findAllByParameterIdIn(parameterIds: Set<Long?>): List<ServiceRefRange>
}