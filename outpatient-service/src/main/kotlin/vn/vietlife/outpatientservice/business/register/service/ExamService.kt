package vn.vietlife.outpatientservice.business.register.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.repository.ExamRepository

@Service
class ExamService(
    private val examRepository: ExamRepository,
) {
    fun findByRegisterCode(registerCode: String) =
        examRepository.findByRegisterCode(registerCode)
}