package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.entity.system.ServiceRefRange
import java.util.*

@Repository
interface ServiceRefRangeRepository : JpaRepository<ServiceRefRange, UUID> {
    fun findAllByParameterIdIn(parameterIds: Set<UUID?>): List<ServiceRefRange>
}