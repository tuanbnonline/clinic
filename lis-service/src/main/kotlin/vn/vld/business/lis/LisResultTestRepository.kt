package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import vn.vld.entity.lis.TestResult
import java.util.*

interface LisResultTestRepository : JpaRepository<TestResult, UUID>