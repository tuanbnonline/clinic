package vn.vietlife.outpatientservice.business.examination.service

import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.core.constant.outpatient.*
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ExaminationSearch
import vn.vietlife.outpatientservice.business.examination.dto.request.NursingCareSearch
import vn.vietlife.outpatientservice.business.examination.dto.response.ExportNursingCareResponseDTO
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.NursingCareProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolEntity
import vn.vietlife.outpatientservice.business.examination.exception.ExamException
import vn.vietlife.outpatientservice.business.examination.repository.*
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterServiceInformation
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.RegisterServiceRequestCancelRequest
import vn.vietlife.outpatientservice.business.register.dto.response.ExportExaminationResponseDTO
import vn.vietlife.outpatientservice.business.register.dto.response.IOutpatientVisit
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterOrderRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.sercurity.abac.AllowedIdsHelper
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import vn.vietlife.utils.abac.AbacDataScopeHelper
import vn.vietlife.utils.datetime.DateTimeUtils
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.jpa.dto.EmpJpaResponse
import vn.vietlife.utils.string.StringFormat
import java.sql.ResultSet
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import java.util.*
import kotlin.jvm.optionals.getOrElse

@Service
class ExamService(
    private val examRepository: ExamRepository,
    private val examProtocolRepository: ExamProtocolRepository,
    private val requestUtils: RequestUtils,
    private val registerRepository: RegisterRepository,
    private val jpaUtils: JpaUtils,
    private val examOverviewReasonRepository: ExamOverviewReasonRepository,
    private var examProtocolDetailRepository: ExamProtocolDetailRepository,
    private val examProtocolGuidelineRepository: ExamProtocolGuidelineRepository,
    private val registerServiceRepository: RegisterServiceRepository,
    private val registerOrderRepository: RegisterOrderRepository,
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val registerOrderService: RegisterOrderService,
    private val jdbcStreamingService: JdbcStreamingService,
    private val registerServiceService: RegisterServiceService,
) {

    @Autowired(required = false)
    private var abacDataScopeHelper: AbacDataScopeHelper? = null

    @Autowired(required = false)
    private var allowedIdsHelper: AllowedIdsHelper? = null
    val logger: Logger = LoggerFactory.getLogger(this::class.java)

    private var filterNursingDate: Boolean = false

    fun findById(id: UUID): ExamEntity {
        return examRepository.findById(id).orElseThrow { ExamException("examNotFound", "Không tìm thấy phiếu khám") }
    }

    fun findByRegisterIdAndStatus(registerId: UUID, status: ExaminationStatus): List<ExamEntity> {
        return examRepository.findAllByRegisterIdAndExamStatus(registerId, status)
    }

    fun findByRegisterCode(registerCode: String) =
        examRepository.findByRegisterCode(registerCode)

    fun search(examinationSearch: ExaminationSearch, pageable: Pageable): Page<IOutpatientVisit> {
        examinationSearch.pid = StringFormat.addWildcards(examinationSearch.pid)
        examinationSearch.fullName = StringFormat.addWildcards(examinationSearch.fullName)
        examinationSearch.registerCode = StringFormat.addWildcards(examinationSearch.registerCode)

        examinationSearch.registerDateTimeFrom =
            examinationSearch.registerDateFrom?.atStartOfDay() ?: LocalDateTime.of(1, Month.JANUARY, 1, 0, 0, 0)
        examinationSearch.registerDateTimeTo =
            examinationSearch.registerDateTo?.plusDays(1)?.atStartOfDay() ?: LocalDateTime.of(
                9999,
                Month.DECEMBER,
                31,
                23,
                59,
                59
            )

        val scopeGroups = abacDataScopeHelper?.getDataScope("EXAMINATION", Action.VIEW)
        val allowedRegisterIds = allowedIdsHelper?.getAllowedIds("EXAMINATION", scopeGroups)

        return examRepository.searchScope(
            examinationSearch,
            FixedCategoryCode.EXAMINATION_CODE.code,
            FeeStatus.PAID,
            requestUtils.getDepartmentId(),
            requestUtils.getEmployeeId(),
            allowedRegisterIds != null,
            allowedRegisterIds ?: emptyList(),
            requestUtils.getSiteId()!!,
            pageable
        )
    }

    fun saveExam(
        registerRequest: RegisterRequest,
        patient: PatientEntity,
        register: RegisterEntity,
        registerServiceInfo: RegisterServiceInformation,
    ): ExamEntity {
        val countExam = examRepository.countByRegisterId(register.id!!)

        val examEntity =
            ExamEntity().apply {
                siteId = requestUtils.getSiteId()
                registerId = register.id
                patientId = patient.id
                serviceId = registerServiceInfo.serviceId
                deptId = registerServiceInfo.deptService
                examNumber = register.code + "-" + (countExam + 1)
                examDocType =
                    if (registerServiceInfo.isPrimaryExamination == true) ExaminationDocType.PRIMARY else ExaminationDocType.SECONDARY
                examDate = LocalDate.now()
                examTime = LocalDateTime.now()
                examStatus = ExaminationStatus.NEW
            }
        return examRepository.save(examEntity)
    }

    fun countByRegisterId(registerId: UUID): Long {
        return examRepository.countByRegisterId(registerId)
    }

    fun checkServiceAndSaveExam(
        registerRequest: RegisterRequest,
        patient: PatientEntity,
        register: RegisterEntity,
        registerServiceInfo: RegisterServiceInformation,
    ): ExamEntity? {
        //Neu dich vu co loai la kham benh thi tao exam
        if (!isMedicalExamService(registerServiceInfo.serviceId)) {
            return null
        }

        return saveExam(
            registerRequest,
            patient,
            register,
            registerServiceInfo
        ).also {
            saveExamOverviewReason(
                registerRequest = registerRequest,
                exam = it
            )
        }
    }

    fun saveExamOverviewReason(
        registerRequest: RegisterRequest,
        exam: ExamEntity,
    ) {
        examOverviewReasonRepository.save(
            ExamOverviewReasonEntity(
                examId = exam.id,
                reasonId = registerRequest.registerInfo?.reason
            )
        )
    }

    private fun isMedicalExamService(serviceId: UUID?): Boolean {
        return examRepository.isMedicalExamService(serviceId)
    }

    fun getMedicalExamServiceIds(serviceIds: List<UUID>): List<UUID> {
        return examRepository.findMedicalExamServices(serviceIds)
    }

    fun saveExam(exam: ExamEntity) = examRepository.save(exam)

    @Transactional
    fun assignDoctor(examId: UUID): EmpJpaResponse? {
        //TODO: tạo exam, không tạo khi chỉ định
        val exam = findById(examId)
        val employee = jpaUtils.getEmployeeByUserId(requestUtils.getUserId()!!)
        val departmentId = requestUtils.getDepartmentId()

        exam.doctorId = employee?.id
        exam.deptId = requestUtils.getDepartmentId()
        if (exam.examStatus == ExaminationStatus.NEW) {
            exam.examStatus = ExaminationStatus.IN_PROGRESS
        }
        examRepository.save(exam)

        val registerServices =
            registerServiceRepository.findByExamIdAndServiceIdAndIsDeletedFalseAndIsActiveTrue(examId, exam.serviceId!!)
        registerServices.forEach {
            it.deptService = departmentId
            it.userService = employee?.id

            it.status = when (it.status) {
                RegisterServiceStatus.CREATED,
                RegisterServiceStatus.PENDING_EXECUTION,
                    -> RegisterServiceStatus.EXECUTING

                else -> it.status
            }
        }
        registerServiceRepository.saveAll(registerServices)

        val register =
            registerRepository.findById(exam.registerId!!)
                .orElseThrow { RegisterNotFoundException("registerNotFound", "Không tìm thấy hồ sơ tiếp nhận") }.apply {
                    status = RegisterStatus.IN_EXAMINATION
                }

        //Update order
        registerOrderService.updateRegisterOrderStatusByRegisterId(register.id!!)

        registerRepository.save(register)

        return employee
    }

    @Transactional
    fun saveExamProtocol(examId: UUID, protocolId: UUID): ExamEntity {
        val exam = findById(examId)
        exam.protocolId = protocolId
        exam.examDate = LocalDate.now()
        exam.examTime = LocalDateTime.now()

        val existExamProtocol =
            examProtocolRepository.findByRegisterIdAndExamIdAndIsActiveTrueAndIsDeletedFalse(exam.registerId!!, examId)
        existExamProtocol?.let { examProtocol ->
            examProtocol.isDeleted = true
            examProtocolRepository.save(examProtocol)

            val existExamProtocolDetails =
                examProtocolDetailRepository.findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(
                    examId,
                    examProtocol.protocolId!!
                )
            existExamProtocolDetails.forEach {
                it.isDeleted = true
            }
            examProtocolDetailRepository.saveAll(existExamProtocolDetails)

            val existExamProtocolGuideline =
                examProtocolGuidelineRepository.findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(
                    examId,
                    examProtocol.protocolId!!
                )
            existExamProtocolGuideline?.let {
                it.isDeleted = true
                examProtocolGuidelineRepository.save(it)
            }
        }

        val examProtocol = ExamProtocolEntity(
            siteId = exam.siteId,
            registerId = exam.registerId,
            patientId = exam.patientId,
            examId = examId,
            protocolId = protocolId,
            userId = exam.doctorId,
            deptId = exam.deptId,
        )

        examProtocolRepository.save(examProtocol)

        return exam
    }

    fun getExamHistories(patientId: UUID) = examRepository.getExamHistory(patientId, ExamIcdType.DEFINITIVE)

    fun switchExamDepartment(examId: UUID, departmentId: UUID): ExamEntity {
        val exam = examRepository.findById(examId)
            .getOrElse { throw ExamException("examNotFound", "Không tìm thấy phiếu khám") }
        exam.deptId = departmentId
        return examRepository.save(exam)
    }

    fun getNursingExams(searchModel: NursingCareSearch, pageable: Pageable): Page<NursingCareProjection> {
        searchModel.pid = StringFormat.addWildcards(searchModel.pid)
        searchModel.registerCode = StringFormat.addWildcards(searchModel.registerCode)
        searchModel.fullName = StringFormat.addWildcards(searchModel.fullName)

        searchModel.examDateFrom = searchModel.examDateFrom ?: LocalDate.of(1, Month.JANUARY, 1)
        searchModel.examDateTo = searchModel.examDateTo ?: LocalDate.of(9999, Month.DECEMBER, 31)

        val filterNursingDate = searchModel.nursingDateFrom != null || searchModel.nursingDateTo != null
        this.filterNursingDate = filterNursingDate

        searchModel.nursingDateFrom = searchModel.nursingDateFrom ?: LocalDateTime.of(
            1,
            Month.JANUARY,
            1,
            0,
            0,
            0
        )
        searchModel.nursingDateTo = searchModel.nursingDateTo ?: LocalDateTime.of(
            9999,
            Month.DECEMBER,
            31,
            23,
            59,
            59
        )

        return examRepository.findNursingExams(filterNursingDate, searchModel, ExamIcdType.DEFINITIVE, requestUtils.getSiteId()!!, pageable)
    }

    //dvu có type khám bệnh thì tạo phiếu khám
    fun saveExamAfterPayment(lstRSServiceTypeKB: List<RegisterServiceEntity>): List<ExamEntity> {
        try {
            if (lstRSServiceTypeKB.isEmpty()) return emptyList()

            val pId = lstRSServiceTypeKB[0].patientId
            val rId = lstRSServiceTypeKB[0].registerId

            val lstExamCheck = if (pId != null && rId != null) {
                examRepository.findAllByPatientIdAndRegisterId(pId, rId)
            } else emptyList()

            var nextNumber = lstExamCheck.mapNotNull { exam ->
                exam.examNumber?.substringAfterLast("-")?.toIntOrNull()
            }.maxOrNull()?.plus(1) ?: 1

            val examEntities = lstRSServiceTypeKB.map { service ->
                val registerEntity = registerRepository.findById(service.registerId!!)
                    .orElseThrow { RuntimeException("Không tìm thấy hồ sơ tiếp nhận") }

                ExamEntity().apply {
                    siteId = requestUtils.getSiteId()
                    registerId = service.registerId!!
                    patientId = service.patientId!!
                    serviceId = service.serviceId!!
                    deptId = null
                    doctorId = null
                    protocolId = null
                    examNumber = "${registerEntity.code}-$nextNumber"
                    examDocType = ExaminationDocType.SECONDARY
                    examDate = LocalDate.now()
                    examTime = LocalDateTime.now()
                    examStatus = ExaminationStatus.NEW
                }.also { nextNumber++ }
            }
            return examRepository.saveAll(examEntities)
        } catch (e: ExamException) {
            logger.error("Error save Exam after payment", e)
            throw e
        }
    }

    fun deleteAllByRegisterId(registerId: UUID): List<ExamEntity> {
        return examRepository.deleteByRegisterId(registerId)
    }

//    @Transactional
//    fun cancelExam(examId: UUID, cancelExamRequest: CancelExamRequest): ExamEntity {
//        val registerId = cancelExamRequest.registerId
//        val primaryExamId = cancelExamRequest.primaryExamId
//
//        val isRegisterPaid = registerServiceRepository.isExamPaid(registerId, examId)
//
//        if (isRegisterPaid) {
//            throw ExamPreconditionFailedException(
//                "examPaid",
//                "This exam contains a paid service, so it cannot be canceled"
//            )
//        }
//
//        var exam = findById(examId).apply {
//            examStatus = ExaminationStatus.CANCELED
//            cancelReason = cancelExamRequest.cancelReason
//            isActive = false
//            isDeleted = true
//        }
//        exam = examRepository.save(exam)
//
//        val registerOrders = registerOrderRepository.findByExamId(examId)
//        val registerServices = registerServiceRepository.findAllByExamId(examId)
//        registerOrders.forEach {
//            it.status = RegisterOrderStatus.CANCELED
////            it.isActive = false
////            it.isDeleted = true
//        }
//        registerServices.forEach {
//            it.status = RegisterServiceStatus.CANCELED
////            it.isActive = false
////            it.isDeleted = true
//        }
//        registerServiceRepository.saveAll(registerServices)
//        registerOrderRepository.saveAll(registerOrders)
//
//        val countExam = examRepository.countByRegisterIdAndIsActiveTrueAndIsDeletedFalse(registerId)
//        if (countExam == 1L) {
//            val register = registerRepository.findById(registerId)
//                .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }
//            register.apply {
//                status = RegisterStatus.CANCELED
//            }
//            registerRepository.save(register)
//        }
//
//        if (primaryExamId != null && exam.examDocType == ExaminationDocType.PRIMARY) {
//            val primaryExam = findById(primaryExamId)
//            primaryExam.examDocType = ExaminationDocType.PRIMARY
//            examRepository.save(primaryExam)
//        }
//
//        return exam
//    }

    @Transactional
    fun cancelExam(examId: UUID, cancelReason: String): ExamEntity {
        val exam = findById(examId)
        if (exam.examStatus == ExaminationStatus.CANCELED) {
            throw ExamException("examCanceled", "Phiếu khám này đã bị hủy.")
        }
        if (exam.examStatus == ExaminationStatus.COMPLETED) {
            throw ExamException("examCompleted", "Phiếu khám đã hoàn thành, không thể hủy.")
        }

        exam.cancelReason = cancelReason

        val registerId = exam.registerId!!
//        val register = registerRepository.findById(registerId)
//            .orElseThrow { RegisterNotFoundException("registerNotFound", "Register not found") }

        val exams = examRepository.findByRegisterIdAndIsDeletedFalse(registerId)

        return if (exam.examDocType == ExaminationDocType.PRIMARY) {
            val secondaryExams = exams.filter { exam -> exam.examDocType == ExaminationDocType.SECONDARY }
            if (secondaryExams.isEmpty()) {
                cancelExam(exam)
            } else {
                if (exams.all { exam -> exam.examStatus == ExaminationStatus.CANCELED || exam.examStatus == ExaminationStatus.COMPLETED }) {
                    cancelExam(exam)
                } else {
                    throw ExamException(
                        "switchPrimaryExam",
                        "Bạn phải chuyển phiếu khám khác thành chính trước khi hủy phiếu này."
                    )
                }
            }
        } else {
            cancelExam(exam)
        }
    }

    @Transactional
    fun cancelExam(exam: ExamEntity): ExamEntity {
        val examId = exam.id!!

        val registerOrders = registerOrderRepository
            .findByExamIdAndIsDeletedFalseAndIsActiveTrue(examId)

        val registerServices = registerServiceRepository
            .findAllByExamIdAndIsDeletedFalseAndIsActiveTrue(examId)

        val currentService = registerServices.firstOrNull {
            it.serviceId == exam.serviceId
        }

        val currentOrder = currentService?.registerOrderId?.let { id ->
            registerOrders.firstOrNull { it.id == id }
        }

        val hasOtherServices = registerServices.any {
            it.serviceId != exam.serviceId
        }

        validateRegisterOrders(currentOrder)
        validateRegisterServices(registerServices, exam.serviceId!!)
        validatePrescriptions(examId)

        if (!hasOtherServices && currentService?.feeStatus == FeeStatus.PAID) {
            registerServiceService.requestCancel(
                RegisterServiceRequestCancelRequest(
                    currentService.id!!,
                    cancelReasonId = null,
                    cancelDescription = "Huỷ phiếu khám",
                    cancelUserId = requestUtils.getEmployeeId()!!
                )
            )
            throw ExamException("requestedCancelExam", "Đã tạo yêu cầu huỷ dịch vụ khám")
        }

        exam.apply {
            examStatus = ExaminationStatus.CANCELED
            finishedAt = LocalDateTime.now()
        }

        currentService?.let {
            it.isCancel = true
            it.status = RegisterServiceStatus.CANCELED
            registerServiceRepository.save(it)
        }

        currentOrder?.let {
            it.status = RegisterOrderStatus.CANCELED
            registerOrderRepository.save(it)
            registerOrderService.updateRegisterOrderStatus(it.id)
        }

        return examRepository.save(exam)
    }

    private fun validateRegisterOrders(currentOrder: RegisterOrderEntity?) {
        if (currentOrder == null) return

        if (currentOrder.status == RegisterOrderStatus.CREATED ||
            currentOrder.status == RegisterOrderStatus.PENDING
        ) {
            throw ExamException(
                "cancelCreatedPendingRegisterOrders",
                "Bạn cần hủy tất cả phiếu chỉ định đã tạo và đang chờ thực hiện trước."
            )
        }
    }

    private fun validateRegisterServices(
        services: List<RegisterServiceEntity>,
        examServiceId: UUID,
    ) {
        val invalid = services.any {
            it.serviceId != examServiceId &&
                    (it.status == RegisterServiceStatus.EXECUTING ||
                            it.status == RegisterServiceStatus.EXECUTED)
        }

        if (invalid) {
            throw ExamException(
                "cannotCancelExamServiceExecutingExecuted",
                "Không thể hủy phiếu khám có dịch vụ đang thực hiện hoặc đã thực hiện."
            )
        }
    }

    private fun validatePrescriptions(examId: UUID) {
        val prescriptions = examPrescriptionRepository.findByExamId(examId)

        if (prescriptions.any { it.status == ExamPrescriptionStatus.RELEASED }) {
            throw ExamException(
                "cannotCancelExamPrescriptionReleased",
                "Không thể hủy phiếu khám có đơn thuốc đã xuất."
            )
        }

        if (prescriptions.any {
                it.status == ExamPrescriptionStatus.PENDING ||
                        it.status == ExamPrescriptionStatus.NOT_PURCHASED
            }) {
            throw ExamException(
                "cancelPendingNotPurchasedPrescriptions",
                "Bạn cần hủy tất cả đơn thuốc đang chờ và chưa mua trước."
            )
        }
    }

    fun deleteAllByIds(ids: List<UUID>): List<ExamEntity> {
        return examRepository.findAllByIdInAndIsDeletedFalse(ids).map {
            it.isDeleted = true
            it
        }.run {
            examRepository.saveAll(this)
        }
    }

    fun updatePrimary(
        primaryId: UUID,
        registerId: UUID,
    ) {
        val exams = examRepository
            .findAllByRegisterIdAndIsDeletedFalse(registerId)

        val updatedExams = exams.mapNotNull { exam ->
            when {
                exam.id == primaryId ->
                    exam.apply { examDocType = ExaminationDocType.PRIMARY }

                exam.examDocType == ExaminationDocType.PRIMARY ->
                    exam.apply { examDocType = ExaminationDocType.SECONDARY }

                else -> null
            }
        }

        examRepository.saveAll(updatedExams)
    }

    fun findPrimaryExamByRegister(registerId: UUID) =
        examRepository.findPrimaryExamByRegister(registerId, ExaminationDocType.PRIMARY)

    fun exportJdbcStreaming(
        examinationSearch: ExaminationSearch,
        response: HttpServletResponse,
    ) {

        val (registerDateFrom, registerDateTo) =
            DateTimeUtils.toDateTimeRange(
                examinationSearch.registerDateFrom,
                examinationSearch.registerDateTo
            )

        examinationSearch.pid = StringFormat.addWildcards(examinationSearch.pid)
        examinationSearch.fullName = StringFormat.addWildcards(examinationSearch.fullName)
        examinationSearch.registerCode = StringFormat.addWildcards(examinationSearch.registerCode)

        examinationSearch.registerDateTimeFrom =
            examinationSearch.registerDateFrom?.atStartOfDay() ?: LocalDateTime.of(1, Month.JANUARY, 1, 0, 0, 0)
        examinationSearch.registerDateTimeTo =
            examinationSearch.registerDateTo?.plusDays(1)?.atStartOfDay() ?: LocalDateTime.of(
                9999,
                Month.DECEMBER,
                31,
                23,
                59,
                59
            )
        val scopeGroups = abacDataScopeHelper?.getDataScope("EXAMINATION", Action.VIEW)
        val allowedRegisterIds = allowedIdsHelper?.getAllowedIds("EXAMINATION", scopeGroups)

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            examRepository.searchScope(
                examinationSearch,
                FixedCategoryCode.EXAMINATION_CODE.code,
                FeeStatus.PAID,
                requestUtils.getDepartmentId(),
                requestUtils.getEmployeeId(),
                allowedRegisterIds != null,
                allowedRegisterIds ?: emptyList(),
                requestUtils.getSiteId()!!,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "examination-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/examination-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportExaminationResponseDTO>()

            val sql = examRepository.buildExportSql(
                examinationSearch,
                FixedCategoryCode.EXAMINATION_CODE.code,
                FeeStatus.PAID,
                requestUtils.getEmployeeId(),
                allowedRegisterIds != null,
                allowedRegisterIds ?: emptyList(),
                registerDateFrom,
                registerDateTo,
                params,
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportExaminationResponseDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportExaminationResponseDTO(
        index: Int,
        rs: ResultSet,
    ): ExportExaminationResponseDTO {

        val dateOfBirth = rs.getTimestamp("dateOfBirth")
        val createdAt = rs.getTimestamp("createdAt")

        val feeStatus = rs.getString("feeStatus")
        val serviceStatus = rs.getString("serviceStatus")
        val examinationStatus = rs.getString("examinationStatus")

        return ExportExaminationResponseDTO(

            index = index,

            registerId = rs.getObject("registerId", UUID::class.java),
            registerCode = rs.getString("registerCode"),
            examNumber = rs.getString("examNumber"),

            patientId = rs.getObject("patientId", UUID::class.java),
            pid = rs.getString("pid"),
            fullName = rs.getString("fullName"),

            genderId = rs.getObject("genderId", UUID::class.java),
            genderName = rs.getString("genderName"),

            phoneNumber = rs.getString("phoneNumber"),
            address = rs.getString("address"),

            dateOfBirthString = DateFormatUtil.formatDateTimeString(dateOfBirth),

            age = rs.getObject("age") as? Int,
            citizenId = rs.getString("citizenId"),

            priority = rs.getObject("priority") as? Boolean,
            priorityId = rs.getObject("priorityId", UUID::class.java),
            priorityName = rs.getString("priorityName"),

            diagnosis = rs.getString("diagnosis"),
            treatmentPlan = rs.getString("treatmentPlan"),

            examinationStatus = StatusLabelUtils.getExaminationStatusLabel(examinationStatus),

            serviceId = rs.getObject("serviceId", UUID::class.java),
            serviceName = rs.getString("serviceName"),

            doctorId = rs.getObject("doctorId", UUID::class.java),
            doctorName = rs.getString("doctorName"),

            createdAtString = DateFormatUtil.formatDateTimeString(createdAt),

            registerType = rs.getObject("registerType", UUID::class.java),
            registerTypeName = rs.getString("registerTypeName"),

            priceType = rs.getObject("priceType", UUID::class.java),

            examId = rs.getObject("examId", UUID::class.java),

            isAppointment = rs.getObject("isAppointment") as? Boolean,

            resourceVisitId = rs.getObject("resourceVisitId", UUID::class.java),
            resourceVisitName = rs.getString("resourceVisitName"),

            resourceUserId = rs.getObject("resourceUserId", UUID::class.java),
            resourceUserName = rs.getString("resourceUserName"),

            feeStatus = StatusLabelUtils.getFeeStatusLabel(feeStatus),
            serviceStatus = StatusLabelUtils.getRegisterServiceStatusLabel(serviceStatus)
        )
    }

    fun exportJdbcStreamingNursingCares(
        searchModel: NursingCareSearch,
        response: HttpServletResponse,
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            getNursingExams(searchModel, PageRequest.of(page, size))
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "nursing-care-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/nursing-care-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportNursingCareResponseDTO>()

            val sql = examRepository.buildNursingCareExportSql(
                searchModel,
                this.filterNursingDate,
                ExamIcdType.DEFINITIVE,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportNursingCareResponseDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportNursingCareResponseDTO(
        index: Int,
        rs: ResultSet,
    ): ExportNursingCareResponseDTO {

        val dateOfBirth = rs.getTimestamp("dateOfBirth")
        val examDate = rs.getTimestamp("examDate")

        val nursingStatus = rs.getString("nursingStatus")

        return ExportNursingCareResponseDTO(

            index = index,

            registerId = rs.getObject("registerId", UUID::class.java),
            registerCode = rs.getString("registerCode"),
            examCode = rs.getString("examCode"),

            patientId = rs.getObject("patientId", UUID::class.java),
            patientName = rs.getString("patientName"),

            genderName = rs.getString("genderName"),
            phoneNumber = rs.getString("phoneNumber"),
            targetName = rs.getString("targetName"),

            dateOfBirthString = DateFormatUtil.formatDateTimeString(dateOfBirth, "dd/MM/yyyy"),

            icd = rs.getString("icd"),
            serviceName = rs.getString("serviceName"),

            doctorId = rs.getObject("doctorId", UUID::class.java),
            doctorName = rs.getString("doctorName"),
            nursingLevel = rs.getString("nursingLevel"),
            note = rs.getString("note"),

            examId = rs.getObject("examId", UUID::class.java),
            examDateString = DateFormatUtil.formatDateTimeString(examDate, "dd/MM/yyyy"),
            nursingStatus = StatusLabelUtils.getExamNursingStatus(nursingStatus),
        )
    }

}