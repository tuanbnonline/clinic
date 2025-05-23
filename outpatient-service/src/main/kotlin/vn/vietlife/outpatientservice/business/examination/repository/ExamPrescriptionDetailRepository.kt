package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.outpatientservice.business.register.dto.response.IExamPatient
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit

interface ExamPrescriptionDetailRepository : JpaRepository<ExamPrescriptionDetailEntity, Long> {
    fun findByPrescriptionId(prescriptionId: Long): List<ExamPrescriptionDetailEntity>
}
