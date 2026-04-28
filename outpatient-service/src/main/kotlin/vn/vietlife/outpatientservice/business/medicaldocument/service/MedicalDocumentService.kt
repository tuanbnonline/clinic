package vn.vietlife.outpatientservice.business.medicaldocument.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.outpatient.MedicalDocumentStatus
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.outpatientservice.business.examination.service.ExaminationService
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocument
import vn.vietlife.outpatientservice.business.medicaldocument.exception.MedicalDocumentException
import vn.vietlife.outpatientservice.business.medicaldocument.exception.MedicalDocumentNotFoundException
import vn.vietlife.outpatientservice.business.medicaldocument.payload.projection.toMedicalDocument
import vn.vietlife.outpatientservice.business.medicaldocument.payload.request.MedicalDocumentSearchRequest
import vn.vietlife.outpatientservice.business.medicaldocument.payload.request.MedicalDocumentSummaryPayload
import vn.vietlife.outpatientservice.business.medicaldocument.payload.response.MedicalDocumentResponse
import vn.vietlife.outpatientservice.business.medicaldocument.payload.response.MedicalDocumentSearchResponse
import vn.vietlife.outpatientservice.business.medicaldocument.repository.*
import vn.vietlife.outpatientservice.business.register.service.CustomerService
import vn.vietlife.outpatientservice.business.register.service.PatientRelativesService
import vn.vietlife.outpatientservice.business.register.service.PatientService
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
class MedicalDocumentService(
    private val medicalDocumentRepository: MedicalDocumentRepository,
    private val medicalDocumentConsumableRepository: MedicalDocumentConsumableRepository,
    private val medicalDocumentOrderRepository: MedicalDocumentOrderRepository,
    private val medicalDocumentPrescriptionRepository: MedicalDocumentPrescriptionRepository,
    private val medicalDocumentNursingCareRepository: MedicalDocumentNursingCareRepository,
    private val registerService: RegisterService,
    private val patientService: PatientService,
    private val examinationService: ExaminationService,
    private val customerService: CustomerService,
    private val patientRelativesService: PatientRelativesService,
    private val examService: ExamService,
    private val adminClient: AdminClient,
    private val requestUtils: RequestUtils,
) {
    fun search(searchRequest: MedicalDocumentSearchRequest, pageable: Pageable): Page<MedicalDocumentSearchResponse> {
        val registerCode = StringFormat.addWildcards(searchRequest.registerCode)
        val patientName = StringFormat.addWildcards(searchRequest.patientName)
        val pid = StringFormat.addWildcards(searchRequest.pid)

        return medicalDocumentRepository.search(registerCode, pid, patientName, searchRequest.status, requestUtils.getSiteId()!!, pageable)
    }

    fun findById(id: UUID) = medicalDocumentRepository.findById(id).orElseThrow {
        MedicalDocumentNotFoundException("medicalDocumentNotFound", "Medical document ID $id does not exist")
    }

    fun findById(registerId: UUID, patientId: UUID, throws: Boolean = true): MedicalDocument? {
        val medicalDocument = medicalDocumentRepository.findBySiteIdAndRegisterIdAndPatientId(requestUtils.getSiteId()!!, registerId, patientId)

        if (medicalDocument == null && throws) {
            throw MedicalDocumentNotFoundException(
                "medicalDocumentNotFound", "Medical document with siteId: ${requestUtils.getSiteId()}, registerId: " +
                        "${registerId}, patientId: ${patientId} does not exist"
            )
        } else {
            return medicalDocument
        }
    }

    fun getMedicalDocument(registerId: UUID, patientId: UUID): MedicalDocumentResponse? {
        val medicalDocument = findById(registerId, patientId)
        return getMedicalDocument(medicalDocument?.id!!)
    }

    fun getMedicalDocument(medicalDocumentId: UUID): MedicalDocumentResponse? {
        val medicalDocument = findById(medicalDocumentId)
        val orders = medicalDocumentOrderRepository.findByMedicalDocumentId(medicalDocumentId)
        val prescriptions = medicalDocumentPrescriptionRepository.findByMedicalDocumentId(medicalDocumentId)
        val nursingCares = medicalDocumentNursingCareRepository.findByMedicalDocumentId(medicalDocumentId)
        val consumables = medicalDocumentConsumableRepository.findByMedicalDocumentId(medicalDocumentId)

        return MedicalDocumentResponse(medicalDocument, orders, prescriptions, nursingCares, consumables)
    }

    @Transactional
    fun saveMedicalDocument(registerId: UUID, patientId: UUID): MedicalDocument {
        val savedMedicalDocument = findById(registerId, patientId, false)

        val register = registerService.findById(registerId)
        if (patientId != register.patientId) {
            throw MedicalDocumentException("patientNotMatch", "Patient ID not match", null)
        }

        val medicalDocument = medicalDocumentRepository.generalInformation(registerId, patientId, ExaminationDocType.PRIMARY.name).toMedicalDocument(
            requestUtils.getSiteId()!!,
            registerId, patientId
        )
        medicalDocument.id = savedMedicalDocument?.id

        return medicalDocumentRepository.save(medicalDocument)
    }

    fun getMedicalDocumentSummary(medicalDocumentId: UUID) = MedicalDocumentSummaryPayload(findById(medicalDocumentId))

    fun updateMedicalDocumentSummary(medicalDocumentId: UUID, medicalDocumentSummaryPayload: MedicalDocumentSummaryPayload): MedicalDocument {
        val medicalDocument = findById(medicalDocumentId).apply {
            treatingDoctor = medicalDocumentSummaryPayload.treatingDoctor
            treatingDoctorName = medicalDocumentSummaryPayload.treatingDoctorName
            summaryPathologicalProcess = medicalDocumentSummaryPayload.summaryPathologicalProcess
            summaryClinicalCourse = medicalDocumentSummaryPayload.summaryClinicalCourse
            summaryParaclinicalResult = medicalDocumentSummaryPayload.summaryParaclinicalResult
            summaryPrimaryDiagnosis = medicalDocumentSummaryPayload.summaryPrimaryDiagnosis
            summarySecondaryDiagnosis = medicalDocumentSummaryPayload.summarySecondaryDiagnosis
            summaryTreatmentMethods = medicalDocumentSummaryPayload.summaryTreatmentMethods
            summaryPatientCondition = medicalDocumentSummaryPayload.summaryPatientCondition
            summaryTreatmentPlan = medicalDocumentSummaryPayload.summaryTreatmentPlan
            summaryTreatmentPlanName = medicalDocumentSummaryPayload.summaryTreatmentPlanName
            summaryNursingCare = medicalDocumentSummaryPayload.summaryNursingCare
            outpatientToDate = medicalDocumentSummaryPayload.outpatientToDate
            xrayCount = medicalDocumentSummaryPayload.xrayCount
            ctScannerCount = medicalDocumentSummaryPayload.ctScannerCount
            ultrasoundCount = medicalDocumentSummaryPayload.ultrasoundCount
            testCount = medicalDocumentSummaryPayload.testCount
            otherCount = medicalDocumentSummaryPayload.otherCount
            totalCount = medicalDocumentSummaryPayload.totalCount
            senderEmployeeId = medicalDocumentSummaryPayload.senderEmployeeId
            senderEmployeeName = medicalDocumentSummaryPayload.senderEmployeeName
            receiverEmployeeId = medicalDocumentSummaryPayload.receiverEmployeeId
            receiverEmployeeName = medicalDocumentSummaryPayload.receiverEmployeeName
            status = MedicalDocumentStatus.COMPLETED
        }

        return medicalDocumentRepository.save(medicalDocument)
    }
}