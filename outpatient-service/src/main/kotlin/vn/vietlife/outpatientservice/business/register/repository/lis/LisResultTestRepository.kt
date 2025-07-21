package vn.vld.business.lis

import org.springframework.data.jpa.repository.JpaRepository
import vn.vld.entity.lis.LisTestResult

interface LisResultTestRepository : JpaRepository<LisTestResult, Long>