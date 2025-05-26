package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingDetailEntity

interface ExamNursingDetailRepository : JpaRepository<ExamNursingDetailEntity, Long> {
    fun findByExamNursingId(examNursingId: Long): List<ExamNursingDetailEntity>
}