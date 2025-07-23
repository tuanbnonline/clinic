package vn.vietlife.outpatientservice.business.cls.gyn

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceTestGyn

@Repository
interface ClsServiceTestGynRepository : JpaRepository<ClsServiceTestGyn, Long> {
}