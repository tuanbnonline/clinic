package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeader
import java.util.Optional

@Repository
interface ClsServiceResultHeaderRepository : JpaRepository<ClsServiceResultHeader, Long> {
    fun findByRegisterOrderNumber(registerOrderNumber: String): Optional<ClsServiceResultHeader>
}
