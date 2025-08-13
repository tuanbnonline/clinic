package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import java.util.*

@Repository
interface ClsServiceResultHeaderRepository : JpaRepository<ServiceResultHeader, UUID> {

    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): Optional<ServiceResultHeader>
    fun findFirstByRegisterOrderId(registerOrderId: Long): Optional<ServiceResultHeader>
    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader>
}
