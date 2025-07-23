package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.dto.labtest.ServiceTestResultResponse
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsServiceResultHeader
import java.util.Optional

@Repository
interface ClsServiceResultHeaderRepository : JpaRepository<ClsServiceResultHeader, Long> {
    fun findByRegisterOrderNumber(registerOrderNumber: String): Optional<ClsServiceResultHeader>
}
