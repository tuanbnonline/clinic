package vn.vietlife.outpatientservice.business.examination.service

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.core.constant.outpatient.*
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.outpatientservice.business.examination.dto.ServiceGroupTypePayload
import vn.vietlife.outpatientservice.business.examination.dto.request.AdditionalSpecialtyRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.PrescriptionHistoriesByRegisterSearch
import vn.vietlife.outpatientservice.business.examination.dto.response.ExportMedicalHistoryLookupPrescriptionDTO
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.PrescriptionHistoryProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.HttpResponseUtil
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.abac.AbacGuard
import vn.vietlife.utils.feign.common.AdminClient
import java.math.BigDecimal
import java.sql.ResultSet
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
    private val requestUtils: RequestUtils,
    private val abacGuard: AbacGuard,
    private val adminClient: AdminClient,
    private val jdbcStreamingService: JdbcStreamingService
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
            RegisterNotFoundException("registerNotFound", "Không tìm thấy hồ sơ tiếp nhận")
        }

        val siteId = requestUtils.getSiteId()
        val deptId = requestUtils.getDepartmentId()
        val userId = requestUtils.getUserId()
        val employeeId = requestUtils.getEmployeeId()

        val typePriceId = registerRepository.findDefaultPriceTyppe(register.id!!)

        val serviceGroups = additionalSpecialties
            .filter { it.serviceTypeId != null && it.serviceGroupId != null && it.serviceGroupCode != null }
            .map {
                ServiceGroupTypePayload(
                    it.serviceTypeId!!,
                    it.serviceGroupId!!,
                    it.serviceGroupCode!!,
                    it.departmentId!!
                )
            }
            .distinct()

        val registerOrders = registerOrderService.saveAll(
            serviceGroups.map {
                RegisterOrderEntity(
                    regNum = register.code,
                    patientId = register.patientId,
                    registerId = register.id,
                    examId = examId,
                    registerOrderNumber = registerOrderService.generateServiceDocNum(
                        it.serviceGroupCode ?: "", register
                    ),
                    serviceTypeId = it.serviceTypeId,
                    serviceGroupId = it.serviceGroupId,
                    deptOrder = deptId,
                    userOrder = employeeId,
                    deptService = it.departmentId,
                    status = RegisterOrderStatus.CREATED,
                    paymentStatus = RegisterOrderPaymentStatus.UN_PAID
                )
            }
        )

        val registerServices = mutableListOf<RegisterServiceEntity>()

        val countExam = examRepository.countByRegisterId(register.id!!)
        var idx = 1

        val exams = additionalSpecialties
            .sortedBy { it.isPrimary }
            .map { specialty ->

                val exam = ExamEntity().apply {
                    this.siteId = siteId
                    this.registerId = register.id!!
                    this.patientId = register.patientId
                    this.serviceId = specialty.serviceId
                    this.deptId = specialty.departmentId
                    this.doctorId = specialty.doctorId
                    this.examNumber = "${register.code}-${countExam + idx}"
                    this.examDocType =
                        if (specialty.isPrimary == true)
                            ExaminationDocType.PRIMARY
                        else
                            ExaminationDocType.SECONDARY
                    this.examDate = LocalDate.now()
                    this.examTime = LocalDateTime.now()
                    this.examStatus = ExaminationStatus.NEW
                }

                idx++

                val registerOrder = registerOrders.find {
                    it.serviceGroupId == specialty.serviceGroupId
                }

                val priceResponse =
                    adminClient.getServicePriceDetail(specialty.serviceId!!, typePriceId!!)

                val priceDetail =
                    if (priceResponse.status == 200) priceResponse.data else emptyMap()

                val registerService = RegisterServiceEntity().apply {

                    this.siteId = siteId
                    this.regNum = register.code
                    this.patientId = register.patientId!!
                    this.registerId = register.id!!
                    this.examId = exam.id

                    this.registerOrderNumber = registerOrder?.registerOrderNumber
                    this.registerOrderId = registerOrder?.id

                    this.orderType = RegisterOrderType.BY_REGISTER
                    this.serviceTypeId = registerOrder?.serviceTypeId
                    this.serviceGroupId = registerOrder?.serviceGroupId
                    this.serviceId = specialty.serviceId

                    this.typePriceId = typePriceId

                    this.priceId = priceDetail?.get("cspId") as UUID?
                    this.price = priceDetail?.get("price") as BigDecimal?

                    this.quantity = 1
                    this.isPayBefore = !(register.noFees ?: false)
                    this.isCombo = false

                    this.deptService = specialty.departmentId
                    this.deptOrder = deptId
                    this.userOrder = userId

                    this.status = RegisterServiceStatus.PENDING_PAYMENT
                    this.feeStatus = FeeStatus.UNPAID
                    this.source = RegisterServiceSource.EXAM
                }

                registerServices.add(registerService)

                exam
            }

        if (additionalSpecialties.any { it.isPrimary == true }) {

            val primaryExam =
                examRepository.findPrimaryExamByRegister(register.id!!, ExaminationDocType.PRIMARY)

            if (primaryExam != null) {

                abacGuard.check(
                    ExamEntity::class,
                    Action.TRANSFER_EXAM,
                    "ExamEntity.id",
                    arrayOf(primaryExam)
                )

                primaryExam.examDocType = ExaminationDocType.SECONDARY
                examRepository.save(primaryExam)
            }
        }

        if (additionalSpecialties.any { it.finishCurrentExamination == true }) {

            examRepository.findById(examId).orElse(null)?.let {

                it.finishedAt = LocalDateTime.now()
                it.examStatus = ExaminationStatus.COMPLETED

                examRepository.save(it)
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

    fun exportJdbcStreaming(
        searchModel: PrescriptionHistoriesByRegisterSearch,
        response: HttpServletResponse
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            getPrescriptionHistoriesByRegister(
                searchModel,
                PageRequest.of(page, size))
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/medical-history-lookup-prescription-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "medical-history-lookup-prescription-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportMedicalHistoryLookupPrescriptionDTO>()

            val sql = examPrescriptionRepository.buildExportSql(
                searchModel,
                ExamPrescriptionType.MEDICINE.name,
                UserStatus.ACTIVE.name,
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
                    mapper = { index, rs -> mapToExportMedicalHistoryLookupPrescriptionDTO(index, rs) }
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

    private fun mapToExportMedicalHistoryLookupPrescriptionDTO(
        index: Int,
        rs: ResultSet
    ): ExportMedicalHistoryLookupPrescriptionDTO {

        val prescriptionDate = rs.getTimestamp("prescriptionDate")

        return ExportMedicalHistoryLookupPrescriptionDTO(

            index = index,

            registerCode = rs.getString("registerCode"),
            prescriptionCode = rs.getString("prescriptionCode"),
            pharmaUnitUseName = rs.getString("pharmaUnitUseName"),
            prescriptionDate = prescriptionDate?.toLocalDateTime(),
            prescriptionDateString = DateFormatUtil.formatDateTimeString(prescriptionDate, "dd/MM/yyyy HH:mm"),
            doctorName = rs.getString("doctorName"),
            pharmaName = rs.getString("pharmaName"),
            pharmaQuantity = rs.getBigDecimal("pharmaQuantity"),
        )
    }
}