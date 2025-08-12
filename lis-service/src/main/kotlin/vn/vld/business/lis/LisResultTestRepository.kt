package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import vn.vld.business.lis.entity.TestResult

interface LisResultTestRepository : JpaRepository<TestResult, Long>