package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository
import java.util.*

@Service
class ExamIcdService(
    private val examIcdRepository: ExamIcdRepository
) {
    fun findByExam(examId: UUID, type: ExamIcdType) = examIcdRepository.findByExamIdAndType(examId, type)
}