package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.core.constant.outpatient.*
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.outpatientservice.business.examination.dto.ServiceGroupTypePayload
import vn.vietlife.outpatientservice.business.examination.dto.request.AdditionalSpecialtyRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.PrescriptionHistoriesByRegisterSearch
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.PrescriptionHistoryProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository
import vn.vietlife.outpatientservice.business.examtemplate.service.ExamTemplateService
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.RequestUtils
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Service
class ExaminationService(
    private val examRepository: ExamRepository,
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val registerRepository: RegisterRepository,
    private val registerOrderService: RegisterOrderService,
    private val registerServiceService: RegisterServiceService,
    private val examTemplateService: ExamTemplateService,
    private val requestUtils: RequestUtils
) {
    fun getPrescriptionHistories(patientId: UUID) = examPrescriptionRepository.getMedicinePrescriptionHistory(
        patientId,
        ExamPrescriptionType.MEDICINE.name,
        UserStatus.ACTIVE.name
    )

    @Transactional
    fun saveAdditionalSpecialties(
        regId: UUID,
        examId: UUID,
        additionalSpecialties: List<AdditionalSpecialtyRequest>
    ): List<ExamEntity> {
        val register = registerRepository.findById(regId).orElseThrow {
            RegisterNotFoundException(
                "registerNotFound",
                "Không tìm thấy đăng ký"
            )
        }

        val serviceGroups = additionalSpecialties
            .filter {
                it.serviceTypeId != null && it.serviceGroupId != null && it.serviceGroupCode != null
            }
            .map {
                ServiceGroupTypePayload(
                    serviceTypeId = it.serviceTypeId!!,
                    serviceGroupId = it.serviceGroupId!!,
                    serviceGroupCode = it.serviceGroupCode!!,
                    departmentId = it.departmentId!!,
                )
            }
            .distinct()

        val registerOrders = registerOrderService.saveAll(
            serviceGroups.map {
                RegisterOrderEntity(
                    regNum = register.code,
                    patientId = register.patientId,
                    registerId = register.id,
//                    registerOrderNumber = registerOrderService.generateServiceDocNum(
//                        it.serviceGroupCode ?: "",
//                        register
//                    ),
                    serviceTypeId = it.serviceTypeId,
                    serviceGroupId = it.serviceGroupId,

                    deptOrder = requestUtils.getDepartmentId(),
                    userOrder = requestUtils.getEmployeeId(),
                    deptService = it.departmentId,
                    status = RegisterOrderStatus.CREATED
                )
            }
        )

        val registerServices = ArrayList<RegisterServiceEntity>()
        val countExam = examRepository.countByRegisterId(register.id!!)
        var idx = 1

        additionalSpecialties.sortedBy { it.isPrimary }
        val exams = additionalSpecialties.map {
            val exam = ExamEntity().apply {
                siteId = requestUtils.getSiteId()
                registerId = register.id!!
                patientId = register.patientId
                serviceId = it.serviceId
                deptId = it.departmentId
                doctorId = it.doctorId
                examNumber = register.code + "-" + (countExam + idx)
                examDocType = if (it.isPrimary == true) ExaminationDocType.PRIMARY else ExaminationDocType.SECONDARY
                examDate = LocalDate.now()
                examTime = LocalDateTime.now()
                examStatus = ExaminationStatus.NEW
            }
            idx++

            registerServices.add(RegisterServiceEntity().apply {
                val registerOrder = registerOrders.find { order -> it.serviceGroupId == order.serviceGroupId }
                it.let {
                    siteId = requestUtils.getSiteId()
                    serviceId = it.serviceId!!
                    deptService = it.departmentId
                    patientId = register.patientId!!
                    registerId = register.id!!
                    regNum = register.code
                    typePriceId = registerRepository.findDefaultRegisterType(register.id!!)

                    quantity = 1
                    status = RegisterServiceStatus.PENDING_PAYMENT
                    registerOrderId = registerOrder?.id
                    registerOrderNumber = registerOrder?.registerOrderNumber
                    orderType = RegisterOrderType.BY_REGISTER
                    serviceTypeId = registerOrder?.serviceTypeId
                    serviceGroupId = registerOrder?.serviceGroupId


                    //TODO: price, cost, combo,...

                    userOrder = requestUtils.getUserId()
                    deptOrder = requestUtils.getDepartmentId()
                }
            })

            exam
        }

        val hasPrimary = additionalSpecialties.any { it.isPrimary == true }
        if (hasPrimary) {
            val primaryExam = examRepository.findPrimaryExamByRegister(register.id!!, ExaminationDocType.PRIMARY)
            if (primaryExam != null) {
                primaryExam.examDocType = ExaminationDocType.SECONDARY
                examRepository.save(primaryExam)
            }
        }
        val hasFinishCurrent = additionalSpecialties.any { it.finishCurrentExamination == true }
        if (hasFinishCurrent) {
            val exam = examRepository.findById(examId).orElse(null)
            if (exam != null) {
                exam.finishedAt = LocalDateTime.now()
                exam.examStatus = ExaminationStatus.COMPLETED
                examRepository.save(exam)
            }
        }
        registerServiceService.saveAll(registerServices)
        return examRepository.saveAll(exams)
    }

    fun getPrescriptionHistoriesByRegister(
        searchModel: PrescriptionHistoriesByRegisterSearch,
        pageable: Pageable
    ): Page<PrescriptionHistoryProjection> {
        return examPrescriptionRepository.getPrescriptionHistoriesByRegister(
            searchModel,
            ExamPrescriptionType.MEDICINE.name,
            UserStatus.ACTIVE.name,
            pageable
        )
    }
}