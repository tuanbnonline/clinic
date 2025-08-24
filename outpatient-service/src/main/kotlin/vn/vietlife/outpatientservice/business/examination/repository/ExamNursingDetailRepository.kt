package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingDetailEntity
import java.util.*

interface ExamNursingDetailRepository : JpaRepository<ExamNursingDetailEntity, UUID> {
    fun findByExamNursingId(examNursingId: UUID): List<ExamNursingDetailEntity>
}