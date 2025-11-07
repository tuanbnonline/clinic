package vn.vietlife.lisservice.business.system.ref_range

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.system.entity.ServiceRefRange
import java.util.*

@Repository
interface ServiceRefRangeRepository : JpaRepository<ServiceRefRange, UUID> {
    fun findAllByParameterIdIn(parameterIds: Set<UUID?>): List<ServiceRefRange>

    @Query(
        """
            FROM ServiceRefRange srr WHERE COALESCE(CAST(srr.serviceId AS string),'')|| COALESCE(CAST(srr.parameterId AS string),'') IN :serviceIdParameterIdList
        """
    )
    fun findAllByConcatServiceIdAndParameterIdIn(serviceIdParameterIdList: List<String>): List<ServiceRefRange>
    fun findAllByServiceId(serviceId: UUID, pageable: Pageable): Page<ServiceRefRange>

    @Modifying
    @Query(
        """
        UPDATE ServiceRefRange SET isDeleted = TRUE
        WHERE serviceId = :serviceId AND parameterId = :parameterId
    """
    )
    fun softDeleteServiceParameterByParameterId(serviceId: UUID, parameterId: UUID)
    fun findByServiceIdAndParameterId(serviceId: UUID, parameterId: UUID?): Optional<ServiceRefRange>
}