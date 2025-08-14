package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vld.business.system.entity.LabAnalyzer
import java.util.*

@Repository
interface LabAnalyzerRepository : JpaRepository<LabAnalyzer, UUID>