package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingPrescriptionEntity

interface ExamNursingPrescriptionRepository : JpaRepository<ExamNursingPrescriptionEntity, Long> {
    fun findByExamNursingDetailId(examNursingDetailId: Long): List<ExamNursingPrescriptionEntity>
}