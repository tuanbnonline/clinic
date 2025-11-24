package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterOutsideDocumentProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterOutsideDocumentEntity
import java.util.*

interface RegisterOutsideDocumentRepository : JpaRepository<RegisterOutsideDocumentEntity, UUID> {

    @Query(
        """
        select rod.*,type.name as outsideDocumentName
        from hms.register_outside_document rod
            left join system.sys_category type on rod.outside_document = type.id and type.is_deleted = false
        where rod.register_id = :registerId
    """, nativeQuery = true
    )
    fun findAllByRegisterId(@Param("registerId") registerId: UUID): MutableList<RegisterOutsideDocumentProjection>
}