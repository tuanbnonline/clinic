package vn.vietlife.business.system.ref_range

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.business.system.entity.ServiceRefRange
import java.util.*

@Repository
interface ServiceRefRangeRepository : JpaRepository<ServiceRefRange, UUID> {
    fun findAllByParameterIdIn(parameterIds: Set<UUID?>): List<ServiceRefRange>

    @Query(
        """
            FROM ServiceRefRange srr WHERE CONCAT(srr.serviceId, srr.parameterId) IN :serviceIdParameterIdList
        """
    )
    fun findAllByConcatServiceIdAndParameterIdIn(serviceIdParameterIdList: List<String>): List<ServiceRefRange>
}