package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vld.business.system.entity.ServiceRefRange

@Repository
interface ServiceRefRangeRepository : JpaRepository<ServiceRefRange, Long> {
    @Query(
        """
            FROM ServiceRefRange srr WHERE CONCAT(srr.serviceId, srr.parameterId) IN :serviceIdParameterIdList
        """
    )
    fun findAllByConcatServiceIdAndParameterIdIn(serviceIdParameterIdList: List<String>): List<ServiceRefRange>
}