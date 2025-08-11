package vn.vld.business.hms

import org.springframework.data.jpa.repository.JpaRepository
import vn.vld.entity.hms.ClsServiceResultTest
import java.util.*

//import vn.vld.entity.lis.LisTestResult

interface ClsServiceTestResultRepository : JpaRepository<ClsServiceResultTest, UUID>