package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import java.util.*

@Repository
interface ClsServiceResultHeaderRepository : JpaRepository<ServiceResultHeader, UUID> {
    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): Optional<ServiceResultHeader>
    fun findFirstByRegisterOrderId(registerOrderId: UUID): Optional<ServiceResultHeader>
    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader>

    @Query(
        """
            SELECT hsrh
            FROM ServiceResultHeader hsrh
            LEFT JOIN Specimen hs ON hs.registerOrderId = hsrh.registerOrderId AND hs.isActive = TRUE AND hs.isDeleted = FALSE
            WHERE hs.sid = :sid AND hsrh.isActive = TRUE AND hsrh.isDeleted = FALSE
        """
    )
    fun findBySid(sid: String): Optional<ServiceResultHeader>
}
