package vn.vietlife.lisservice.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.lis.entity.TestResult
import java.util.*

@Repository
interface TestResultRepository : JpaRepository<TestResult, UUID>