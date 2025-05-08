package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository

@Service
class ExamService(
    private val examRepository: ExamRepository,
) {
    fun findByRegisterCode(registerCode: String) =
        examRepository.findByRegisterCode(registerCode)
}