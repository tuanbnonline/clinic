package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingEntity

interface ExamNursingRepository : JpaRepository<ExamNursingEntity, Long> {
    fun findByExamId(examId: Long): ExamNursingEntity?

    fun findByRegisterIdAndExamIdAndId(registerId: Long, examId: Long, id: Long): ExamNursingEntity?
}