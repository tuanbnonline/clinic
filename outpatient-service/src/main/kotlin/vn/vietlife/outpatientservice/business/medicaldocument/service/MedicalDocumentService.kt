package vn.vietlife.outpatientservice.business.medicaldocument.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.outpatientservice.business.examination.service.ExaminationService
import vn.vietlife.outpatientservice.business.medicaldocument.repository.MedicalDocumentRepository
import vn.vietlife.outpatientservice.business.register.service.RegisterService

@Service
class MedicalDocumentService(
    private val medicalDocumentRepository: MedicalDocumentRepository,
    private val registerService: RegisterService,
    private val examinationService: ExaminationService,
    private val examService: ExamService,

) {
}