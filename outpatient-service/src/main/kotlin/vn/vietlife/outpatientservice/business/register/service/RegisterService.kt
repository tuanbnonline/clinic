package vn.vietlife.outpatientservice.business.register.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.*
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.event.RegistrationServiceDeletedEvent
import vn.vietlife.outpatientservice.business.event.RegistrationServicePendingEvent
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.outpatientservice.business.register.dto.request.*
import vn.vietlife.outpatientservice.business.register.dto.response.*
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterEntityProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterHistoryProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.SummaryPatientProjection
import vn.vietlife.outpatientservice.business.register.entity.*
import vn.vietlife.outpatientservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import vn.vietlife.utils.abac.AbacGuard
import vn.vietlife.utils.datetime.DateTimeUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.CustomerClient
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.feign.dto.request.CommonSearchModel
import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedServiceFeignRequest
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.string.StringFormat
import java.sql.ResultSet
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.*

@Service
@Transactional
class RegisterService(
    val eventPublisher: ApplicationEventPublisher,
    private val registerRepository: RegisterRepository,
    private val patientService: PatientService,
    private val patientRelativesService: PatientRelativesService,
    private val modelMapper: ModelMapper,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val registerServiceService: RegisterServiceService,
    private val examService: ExamService,
    private val registerPolicyService: RegisterPolicyService,
    private val customerClient: CustomerClient,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val adminClient: AdminClient,
    private val patientInsuranceService: PatientInsuranceService,
    private val fileClient: FileClient,
    private val registerOrderService: RegisterOrderService,
    private val abacGuard: AbacGuard,
    private val jdbcStreamingService: JdbcStreamingService,
) {

    //    @AbacCheck(RegisterEntity::class, Action.ADD)
    fun register(dto: RegisterRequest, resource: PatientResource = PatientResource.CLINIC_SYSTEM): RegisterEntity {
        //Thong tin hanh chinh va thong tin bo sung
        //Neu co benh nhan roi thi update
        val patient = if (dto.administrativeInfo.id == null) {
            patientService.createPatient(dto, resource)
        } else {
            patientService.updatePatient(dto.administrativeInfo.id!!, dto, resource)
        }
        //Thong tin nguoi than
        val patientRelative = patientRelativesService.savePatientRelatives(dto, patient.id!!)

        //Thong tin tiep nhan
        val registerEntity = createRegisterInfo(dto, patient, patientRelative)
        //Luu thong tin bao hiem tu nhan o duoi de lay id
        patientInsuranceService.saveFromRegister(dto, registerEntity)
        //Thong tin dang ki dich vu
        //Nếu thanh toán sau: tạo exam trạng thái chờ khám
        //Nếu không thanh toán sau: chưa tạo exam, thu phí xong mới tạo exam

        val registerServices = mutableListOf<RegisterServiceEntity>()

        dto.registerServiceInfo?.forEach {
            //            if (dto.registerInfo?.noFees == true) {
            val exam = examService.checkServiceAndSaveExam(dto, patient, registerEntity, it)
//            }
            val registerOrder = registerServiceService.createRegisterOrder(it, registerEntity, exam)
            registerServices.add(
                registerServiceService.createRegisterService(
                    it,
                    registerEntity,
                    registerOrder,
                    exam,
                    if (dto.registerInfo?.isInsurance == true) true else (dto.registerInfo?.noFees ?: false)
                )
            )
        }
        onRegisterServiceByRegisterIdChanged(registerEntity.id!!)

        //Save register
        saveRegisterPolicy(
            dto = dto,
            registerEntity = registerEntity,
        )

        //Link appointment
        if (dto.appointmentId != null) {
            customerClient.assignRegisterToAppointmentAndComplete(
                registerId = registerEntity.id!!,
                id = dto.appointmentId!!
            )
        }

        registerServiceService.createDiscountFromPromotion(registerEntity, registerServices)

        return registerEntity
    }

    private fun createRegisterInfo(
        dto: RegisterRequest,
        patient: PatientEntity,
        patientRelative: PatientRelativesEntity?,
    ): RegisterEntity {
        return RegisterEntity(dto).apply {
            registerDate = LocalDateTime.now()
            isAppointment = dto.appointmentId != null
            appointmentId = dto.appointmentId
            status = RegisterStatus.NEW
            patientId = patient.id
            age = if (patient.dateOfBirth != null) ChronoUnit.YEARS.between(
                patient.dateOfBirth,
                LocalDate.now()
            ) else null
            monthOld = if (age?.equals(0L) == true) ChronoUnit.MONTHS.between(
                patient.dateOfBirth,
                LocalDate.now()
            ) else null
            addressId = patient.addressId
            addressDetail = patient.address
            fullAddress = patient.fullAddress
            reason = getRegisterReasonId(dto)

            val indexSeq = getIndex()
            index = indexSeq.currentSeq.toLong()
            code = generateCode(indexSeq)
            registerEmpId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }

            personalDocType = dto.additionalInfo?.idDocType
            //Ktra docType
            setPersonalDocType(this, dto)
            relativeId = dto.relativeInfo?.relation
            internalDoctorId = dto.registerInfo?.internalDoctorId
            internalSiteId = dto.registerInfo?.internalSiteId

            emergency = dto.registerInfo?.emergency
            registerRepository.save(this)

        }
    }

    //    @AbacCheck(RegisterEntity::class, Action.EDIT, idPath = "id")
    fun updateRegister(
        id: UUID,
        dto: RegisterRequest,
        resource: PatientResource = PatientResource.CLINIC_SYSTEM,
    ): RegisterEntity {
        //Thong tin hanh chinh va thong tin bo sung
        //Neu co benh nhan roi thi update
        val patient = if (dto.administrativeInfo.id == null) {
            patientService.createPatient(dto, resource)
        } else {
            patientService.updatePatient(dto.administrativeInfo.id!!, dto, resource)
        }
        //Thong tin nguoi than
        val patientRelative = patientRelativesService.savePatientRelatives(dto, patient.id!!)
        //Thong tin tiep nhan
        val registerEntity = updateRegisterInfo(id, dto, patient, patientRelative)
        patientInsuranceService.saveFromRegister(dto, registerEntity)

        var registerServiceEntitis = listOf<RegisterServiceEntity>()
        //Sửa exam thì mới được sửa
        if (checkCanUpdateRegisterService(registerEntity)) {
            //tvcu Xoa CLS đối với Thanh toán sau
            registerServiceService.getAllByRegisterId(id)
                .filter { it.isPayBefore == false }
                .takeIf {
                    it.isNotEmpty()
                }
                ?.let { registerServices ->
                    val serviceGroupIds = registerServices.map { it.serviceGroupId!! }.toSet()
                    val serviceGroupMap = adminClient.findAllServiceGroupByIdIn(serviceGroupIds).run {
                        if (status == HttpStatus.OK.value()) data.content else throw OperationException(
                            "findAllServiceGroupByIdIn.Failed",
                            message!!
                        )
                    }.associateBy { it.id }

                    registerServices.map {
                        DeletedServiceFeignRequest().apply {
                            registerOrderId = it.registerOrderId
                            registerServiceId = it.id
                            serviceTypeCode = serviceGroupMap[it.serviceGroupId]!!.typeCode
                            serviceGroupId = it.serviceGroupId
                            serviceGroupCode = serviceGroupMap[it.serviceGroupId]!!.code
                        }
                    }.let {
                        eventPublisher.publishEvent(RegistrationServiceDeletedEvent(it))
                    }
                }
            registerServiceEntitis = handleExamOrderRegisterService(
                registerId = id,
                dto = dto,
                patient = patient,
                registerEntity = registerEntity
            )

            onRegisterServiceByRegisterIdChanged(id)
        }

        //Luu chuong trinh khuyen mai, voucher,the,...
        saveRegisterPolicy(
            dto = dto,
            registerEntity = registerEntity,
        )
        if (dto.appointmentId != null) {
            customerClient.assignRegisterToAppointmentAndComplete(
                registerId = registerEntity.id!!,
                id = dto.appointmentId!!
            )
        }

        registerServiceService.createDiscountFromPromotion(
            registerEntity,
            registerServiceService.getAllByRegisterId(registerEntity.id!!)
        )

        return registerEntity
    }

    private fun handleExamOrderRegisterService(
        registerId: UUID,
        dto: RegisterRequest,
        patient: PatientEntity,
        registerEntity: RegisterEntity,
    ): List<RegisterServiceEntity> {
        val registerServices = dto.registerServiceInfo ?: return emptyList()
        val deletedRegisterService = registerServices.filter { it.isDeleted == true }
        val modifyRegisterService = registerServices.filter { it.id != null }
        val createdRegisterService = registerServices.filter { it.id == null }

        //Xóa
        //Xóa exam
        //Lúc chỉ định dịch vụ lẻ, hoặc tiếp nhận chưa gắn registerServiceId vào exam
        val deleteExamIds = deletedRegisterService.mapNotNull { it.examId }
        examService.deleteAllByIds(deleteExamIds)

        val deleteRegisterServiceIds = deletedRegisterService.mapNotNull { it.id }
        registerServiceService.deleteAllByIds(deleteRegisterServiceIds)

        val candidateDeleteOrderIds = deletedRegisterService.mapNotNull { it.registerOrderId }
        registerOrderService.deleteByCandidateOrderIds(candidateDeleteOrderIds)

        //Update
        modifyRegisterService.firstOrNull { it.isPrimaryExamination == true && it.examId != null }?.examId?.let {
            examService.updatePrimary(it, registerId)
        }

        val isPayBefore = dto.registerInfo?.isInsurance != true

        val services = registerServiceService
            .getAllByIds(modifyRegisterService.mapNotNull { it.id })
            .onEach { it.isPayBefore = isPayBefore }

        registerServiceService.saveAll(services)

        val registerServiceEntitis = mutableListOf<RegisterServiceEntity>()

        //Create
        createdRegisterService.forEach {
            val exam = examService.checkServiceAndSaveExam(dto, patient, registerEntity, it)
            val registerOrder = registerServiceService.updateRegisterOrder(it, registerEntity, exam)
            registerServiceEntitis.add(
                registerServiceService.updateRegisterService(
                    it,
                    registerEntity,
                    registerOrder,
                    exam,
                    if (dto.registerInfo?.isInsurance == true) true else (dto.registerInfo?.noFees ?: false)
                )
            )
        }

        return registerServiceEntitis
    }

    fun onRegisterServiceByRegisterIdChanged(registerId: UUID) {
        //Chỉ lấy những dịch vụ mà notResult = false
        registerServiceService.getAllIdByRegisterIdAndNotResultFalse(registerId)
            .map { it.getId()!! }
            .takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(RegistrationServicePendingEvent(it))
            }
    }

    private fun updateRegisterInfo(
        id: UUID,
        dto: RegisterRequest,
        patient: PatientEntity,
        patientRelative: PatientRelativesEntity?,
    ): RegisterEntity {
        return findById(id).apply {
            isAppointment = dto.appointmentId != null
            appointmentId = dto.appointmentId
            patientId = patient.id
            age = if (patient.dateOfBirth != null) ChronoUnit.YEARS.between(
                patient.dateOfBirth,
                LocalDate.now()
            ) else null
            monthOld = if (age?.equals(0L) == true) ChronoUnit.MONTHS.between(
                patient.dateOfBirth,
                LocalDate.now()
            ) else null
            addressId = patient.addressId
            addressDetail = patient.address
            fullAddress = patient.fullAddress

            registerType = dto.registerInfo?.registerType
            customerType = dto.registerInfo?.customerType
            groupPatient = dto.registerInfo?.groupPatient
            requestType = dto.registerInfo?.requestType
            resourceVisit = dto.registerInfo?.resourceVisit
            resourceUser = dto.registerInfo?.resourceUser
            isInsurance = dto.registerInfo?.isInsurance
            insId = dto.registerInfo?.insId
            reason = getRegisterReasonId(dto)
            noFees = dto.registerInfo?.noFees ?: false

            prioritize = dto.registerInfo?.prioritize
            registerNote = dto.registerInfo?.registerNote
            priorityType = dto.registerInfo?.priorityType

            setPersonalDocType(this, dto)
            relativeId = dto.relativeInfo?.relation

            isExam = dto.registerInfo?.isExam
            registerEmpId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
            diagnosis = dto.registerInfo?.diagnosis
            resourceCooperate = dto.registerInfo?.resourceCooperate
            internalSiteId = dto.registerInfo?.internalSiteId
            internalDoctorId = dto.registerInfo?.internalDoctorId
            emergency = dto.registerInfo?.emergency
            registerRepository.save(this)
        }
    }

    fun update(id: UUID, dto: RegisterRequest): RegisterEntity {
        findById(id)
        val registerEntity = modelMapper.map(dto, RegisterEntity::class.java)
        registerEntity.apply {
            this.id = id
        }
        return registerRepository.save(registerEntity)
    }

    fun findById(id: UUID): RegisterEntity {
        return registerRepository.findById(id)
            .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }
    }

    fun searchAll(
        searchModel: RegisterSearchModel,
        pageable: Pageable,
    ): Page<RegisterProjection> {
        return registerRepository.search(searchModel, pageable, siteId = requestUtils.getSiteId())
    }

    //Tao mã tiếp nhận
    private fun generateCode(index: SeqGenerateTableEntity): String {
        val now = LocalDate.now()
        val siteCode = jpaUtils.getSiteById(requestUtils.getSiteId()!!)?.code
        val fixCode = "HS"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val current = index.currentSeq.toString().padStart(4, '0')
        seqGenerateTableService.saveSeqGenerateTable(index.apply { currentSeq++ })
        return "$fixCode.$siteCode.$dateCode.$current"
    }

    private fun getIndex(): SeqGenerateTableEntity = seqGenerateTableService.getByTableRegisterService()

    fun getByIdDetail(id: UUID): RegisterDetailResponse {
        val rs = RegisterDetailResponse()
//        val register = findById(id)
        val register = findByIdWithDocTypeCode(id)
        val patient = patientService.findById(register.getPatientId()!!)
        val avatar = try {
            fileClient.getByObjectIdAndObjectType(patient.id!!, ObjectType.PATIENT).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data?.firstOrNull()
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
        //Khong co nguoi than vi load theo loai
        modelMapper.map(register, rs.registerInfo)
//        val registerService = registerServiceService.findFirstByRegisterIdOrderByCreatedTime(id)
        val registerServices = registerServiceService.findByRegisterIdOrderByCreatedTime(id)

        val insuranceInfo = patientInsuranceService.getByRegisterId(id)
        rs.registerInfo.isInsurance = register.getIsInsurance()
        insuranceInfo?.let { modelMapper.map(it, rs.registerInfo.insuranceInfo) }

        modelMapper.map(patient, rs.administrativeInfo)
        rs.administrativeInfo.avatarAttachment = avatar

        rs.administrativeInfo.run {
            this.fromRegister(register)
        }
        modelMapper.map(patient, rs.additionalInfo)
        rs.registerServiceInfo = registerServices?.map {
            val e = modelMapper.map(it, RegisterServiceInformation::class.java)
            e.priceTypeId = it.getTypePriceId()
            e.isCombo = it.getIsCombo()
            e.price = if (it.getIsCombo() == true) it.getComboPrice() else it.getPrice()
            e.isPrimaryExamination = it.getIsPrimaryExamination()
            e
        } ?: emptyList()
//        if (registerService != null) {
//            modelMapper.map(registerService, rs.registerServiceInfo)
////            rs.registerServiceInfo.apply {
////                priceTypeId = registerService.typePriceId
////            }
//        }

        registerPolicyService.getAllByRegisterId(id).forEach {
            when {
                it.getComboId() != null -> rs.registerPoliciesInfo.combos.add(it)
                it.getVoucherId() != null -> rs.registerPoliciesInfo.vouchers.add(it)
                it.getMemberCardId() != null -> rs.registerPoliciesInfo.memberCards.add(it)
                it.getPromotionId() != null -> rs.registerPoliciesInfo.promotions.add(it)
                it.getPricePolicyId() != null -> rs.registerPoliciesInfo.pricePolicies.add(it)
            }
        }
        rs.canUpdateRegisterService = checkCanUpdateRegisterService(RegisterEntity(register))

        return rs
    }

    private fun findByIdWithDocTypeCode(id: UUID): RegisterEntityProjection {
        return registerRepository.findByIdWithDocTypeCode(id)
    }

    private fun checkCanUpdateRegisterService(register: RegisterEntity): Boolean {
        if (register.status != RegisterStatus.NEW) return false
        //Thanh toan roi thi khong dc sua
        if (registerServiceService.isRegisterIsPaid(registerId = register.id!!)) return false

        return true
    }

    fun findByCodeLike(code: String) =
        registerRepository.findByCodeLikeIgnoreCaseAndIsDeletedFalseAndIsActiveTrue(StringFormat.addWildcards(code))

    fun findByCode(code: String) = registerRepository.findByCodeAndIsDeletedFalseAndIsActiveTrue(code)

    fun findByPatient(patientId: UUID) = registerRepository.findByPatientIdAndIsDeletedFalseAndIsActiveTrue(patientId)

    fun findOutpatientVisitByCode(code: String) = registerRepository.findOutpatientVisitByCode(code)

    fun getFeeHistories(registerId: UUID) = registerRepository.getFeeHistories(registerId)

    fun searchRegisterVitalSign(
        searchParam: RegisterVitalSignSearch,
        pageable: Pageable,
    ): Page<RegisterVitalSignResponse> {
        searchParam.patientName = StringFormat.addWildcards(searchParam.patientName)
        searchParam.registerNumber = StringFormat.addWildcards(searchParam.registerNumber)
        searchParam.pid = StringFormat.addWildcards(searchParam.pid)
        searchParam.phoneNumber = StringFormat.addWildcards(searchParam.phoneNumber)

        searchParam.registerDateFrom =
            if (searchParam.registerDateFrom == null) LocalDate.of(
                0,
                Month.JANUARY,
                1
            ) else searchParam.registerDateFrom
        searchParam.registerDateTo =
            if (searchParam.registerDateTo == null) LocalDate.of(
                9999,
                Month.DECEMBER,
                31
            ) else searchParam.registerDateTo

        return registerRepository.searchRegisterVitalSign(
            searchParam,
            searchParam.registerDateFrom!!.atStartOfDay(),
            searchParam.registerDateTo!!.plusDays(1).atStartOfDay(),
            requestUtils.getSiteId()!!,
            pageable
        )
    }

    fun findRegisterStandaloneService(registerCode: String) =
        registerRepository.findRegisterStandaloneService(registerCode)

    fun getAllRegisterByPatientId(patientId: UUID, pageable: Pageable): Page<RegisterHistoryProjection> {
        return registerRepository.getAllRegisterByPatientId(patientId, pageable)
    }

    fun getSummaryByPatientId(patientId: UUID): SummaryPatientProjection {
        return registerRepository.getSummaryByPatientId(patientId)
    }

    private fun saveRegisterPolicy(dto: RegisterRequest, registerEntity: RegisterEntity) {
        val registerDate = registerEntity.registerDate?.toLocalDate()
        val combos = dto.registerPoliciesInfo?.combos?.map {
            val combo =
                customerClient.searchServiceCustomerCombo(serviceCustomerComboId = it.comboId, Pageable.ofSize(1))
                    .run {
                        if (this.status == HttpStatus.OK.value()) {
                            this.data.content.first()
                        } else null
                    }
            RegisterPolicyEntity(
                registerDate = registerDate,
                refId = it.comboId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.SERVICE_COMBO,
                refValue = combo?.comboName,
            )
        } ?: emptyList()
        val voucher = dto.registerPoliciesInfo?.vouchers?.map {
            val voucher = customerClient.searchVoucherSerial(voucherSerialId = it.voucherId, Pageable.ofSize(1)).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data.content.firstOrNull()
                } else null
            }
            RegisterPolicyEntity(
                registerDate = registerDate,
                refId = it.voucherId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.VOUCHER,
                refValue = voucher?.serial,
            )
        } ?: mutableListOf()
        val membershipCard = dto.registerPoliciesInfo?.memberCards?.map {
            val card =
                customerClient.searchMembershipSerial(membershipSerialId = it.memberCardId, Pageable.ofSize(1)).run {
                    if (this.status == HttpStatus.OK.value()) {
                        this.data.content.firstOrNull()
                    } else null
                }
            RegisterPolicyEntity(
                registerDate = registerDate,
                refId = it.memberCardId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.MEMBERSHIP_CARD,
                refValue = card?.serial,
            )
        } ?: mutableListOf()
        val promotionProgram = dto.registerPoliciesInfo?.promotions?.map {
            val program = customerClient.searchPromotionPrograms(programId = it.promotionId, Pageable.ofSize(1)).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data.content.firstOrNull()
                } else null
            }
            RegisterPolicyEntity(
                registerDate = registerDate,
                refId = it.promotionId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.PROMOTION_PROGRAM,
                refValue = program?.name,
            )
        } ?: mutableListOf()
        val pricePolicies = dto.registerPoliciesInfo?.pricePolicies?.map {
            val pricePolicy =
                customerClient.searchPricePolicy(pricePolicyId = it.pricePolicyId, Pageable.ofSize(1)).run {
                    if (this.status == HttpStatus.OK.value()) {
                        this.data.content.firstOrNull()
                    } else null
                }
            RegisterPolicyEntity(
                registerDate = registerDate,
                refId = it.pricePolicyId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.PRICE_POLICY,
                refValue = pricePolicy?.name,
            )
        } ?: mutableListOf()

        registerPolicyService.saveAllWithRegisterId(
            registerId = registerEntity.id!!,
            combos + voucher + membershipCard + promotionProgram + pricePolicies
        )
    }

    fun setPersonalDocType(registerEntity: RegisterEntity, dto: RegisterRequest) {
        registerEntity.personalDocType = dto.additionalInfo?.idDocType
        val idDocTypeCode = registerEntity.personalDocType?.let {
            adminClient.getByCategoryById(
                it
            ).run {
                if (this.status == HttpStatus.OK.value()) {
                    this.data?.code?.let { code ->
                        RegisterIdDocTypeCode.entries.first { item -> item.name == code }
                    }
                } else {
                    null
                }
            }
        }
        when (idDocTypeCode) {
            RegisterIdDocTypeCode.ID02 -> {
                registerEntity.personalDocNumber = dto.additionalInfo?.otherDocumentNumber
                registerEntity.personalDocDateStart = dto.additionalInfo?.otherDocumentIssueDate
                registerEntity.personalDocDateEnd = dto.additionalInfo?.otherDocumentExpiredDate
                registerEntity.personalDocIssuedBy = dto.additionalInfo?.otherDocumentIssueBy

            }

            RegisterIdDocTypeCode.ID01 -> {
                registerEntity.personalDocNumber = dto.additionalInfo?.idNum
                registerEntity.personalDocDateStart = dto.additionalInfo?.idIssueDate
                registerEntity.personalDocDateEnd = dto.additionalInfo?.idExpiredDate
                registerEntity.personalDocIssuedBy = dto.additionalInfo?.idIssueBy
            }

            RegisterIdDocTypeCode.ID03 -> {
                registerEntity.personalDocNumber = dto.additionalInfo?.passportNumber
                registerEntity.personalDocDateStart = dto.additionalInfo?.passportIssueDate
                registerEntity.personalDocDateEnd = dto.additionalInfo?.passportExpiredDate
                registerEntity.personalDocIssuedBy = dto.additionalInfo?.passportIssueBy
            }

            null -> return
        }
    }

    fun getDefaultPriceType(registerId: UUID) = registerRepository.findDefaultPriceTyppe(registerId)
    fun cancelRegisterById(registerId: UUID): RegisterEntity {
        return findById(registerId).apply {
            status = RegisterStatus.CANCELED
            registerRepository.save(this)
        }
    }

    fun finishRegister(registerId: UUID): RegisterEntity {

        val register = findById(registerId)
        val primaryExam = examService.findPrimaryExamByRegister(registerId)

        if (primaryExam != null) {
            abacGuard.check(ExamEntity::class, Action.FINISH, "ExamEntity.id", arrayOf(primaryExam))
        }

        return register.apply {
            status = RegisterStatus.FINISHED
            registerRepository.save(this)
        }
    }

    fun getRegisterReasonId(request: RegisterRequest): UUID? {
        val info = request.registerInfo ?: return null

        // TH1: đã có reason id
        info.reason?.let { return it }

        // TH2: chưa có id nhưng có reasonName → cần tạo mới
        val reasonName = info.reasonName?.trim().takeIf { it?.isNotEmpty() == true } ?: return null
        val categoryExistsResponse =
            adminClient.searchCommon<LinkedHashMap<String, Any>>("EXAM_REASON", CommonSearchModel(name = reasonName))
        val categoryExistsId = categoryExistsResponse.data.content.firstOrNull()
        if (categoryExistsId != null) return UUID.fromString(categoryExistsId["id"] as String)
        val response = adminClient.saveCommonCategory(
            "EXAM_REASON",
            mapOf("name" to reasonName)
        )

        return if (response.status == HttpStatus.OK.value()) {
            response.data?.let {
                val id = UUID.fromString(it["id"] as String)
                //Gán lại để lúc lưu exam overview sử dụng
                request.registerInfo?.reason = id
                id
            }
        } else {
            null
        }
    }

    fun exportJdbcStreamingVitalSign(
        searchParam: RegisterVitalSignSearch,
        response: HttpServletResponse,
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            searchRegisterVitalSign(searchParam, PageRequest.of(page, size))
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "vital-sign-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/vital-sign-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportVitalSignResponseDTO>()

            val sql = registerRepository.buildRegisterVitalSignSql(
                searchParam,
                searchParam.registerDateFrom!!.atStartOfDay(),
                searchParam.registerDateTo!!.plusDays(1).atStartOfDay(),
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
                    mapper = { index, rs -> mapToExportVitalSignResponseDTO(index, rs) }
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

    private fun mapToExportVitalSignResponseDTO(
        index: Int,
        rs: ResultSet,
    ): ExportVitalSignResponseDTO {

        val dateOfBirth = rs.getTimestamp("dateOfBirth")
        val registerDate = rs.getTimestamp("registerDate")
        val createdDate = rs.getTimestamp("createdDate")

        return ExportVitalSignResponseDTO(

            index = index,

            registerId = rs.getObject("registerId", UUID::class.java),
            registerCode = rs.getString("registerCode"),
            patientId = rs.getObject("patientId", UUID::class.java),
            patientCode = rs.getString("patientCode"),
            patientName = rs.getString("patientName"),
            address = rs.getString("address"),
            genderName = rs.getString("genderName"),
            phoneNumber = rs.getString("phoneNumber"),
            requestType = rs.getObject("requestType", UUID::class.java),
            requestTypeName = rs.getString("requestTypeName"),
            receptionistName = rs.getString("receptionistName"),
            dateOfBirthString = DateFormatUtil.formatDateTimeString(dateOfBirth, "dd/MM/yyyy"),
            createdDateString = DateFormatUtil.formatDateTimeString(createdDate, "dd/MM/yyyy HH:mm"),
            registerDateString = DateFormatUtil.formatDateTimeString(registerDate, "dd/MM/yyyy"),
        )
    }

    fun exportJdbcStreamingRegisters(
        searchParam: RegisterSearchModel,
        response: HttpServletResponse,
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            registerRepository.search(
                searchParam,
                PageRequest.of(page, size),
                ExaminationDocType.PRIMARY,
                FeeStatus.PAID,
                requestUtils.getSiteId()
            )
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/registers-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "registers-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportRegisterDTO>()

            val sql = registerRepository.buildRegisterSql(
                searchParam,
                ExaminationDocType.PRIMARY,
                FeeStatus.PAID,
                requestUtils.getSiteId(),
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
                    mapper = { index, rs -> mapToExportRegistersResponseDTO(index, rs) }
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

    private fun mapToExportRegistersResponseDTO(
        index: Int,
        rs: ResultSet,
    ): ExportRegisterDTO {

        val dateOfBirth = rs.getTimestamp("dateOfBirth")
        val createdAt = rs.getTimestamp("createdAt")
        val registerDate = rs.getTimestamp("registerDate")

        return ExportRegisterDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),

            patientCode = rs.getString("patientCode"),
            registerCode = rs.getString("registerCode"),
            fullName = rs.getString("fullName"),

            dateOfBirthString = DateFormatUtil.formatDateTimeString(dateOfBirth, "dd/MM/yyyy"),

            gender = rs.getString("gender"),
            phoneNumber = rs.getString("phoneNumber"),

            createdAt = createdAt?.toLocalDateTime(),
            createdAtString = DateFormatUtil.formatDateTimeString(createdAt, "dd/MM/yyyy"),

            registerDate = registerDate?.toLocalDateTime(),
            registerDateString = DateFormatUtil.formatDateTimeString(registerDate, "dd/MM/yyyy"),

            address = rs.getString("address"),
            fullAddress = rs.getString("fullAddress"),

            requestType = rs.getObject("requestType", UUID::class.java),
            requestTypeName = rs.getString("requestTypeName"),

            doctorId = rs.getObject("doctorId", UUID::class.java),
            doctorName = rs.getString("doctorName"),

            deptId = rs.getObject("deptId", UUID::class.java),
            deptName = rs.getString("deptName"),

            registerEmpId = rs.getObject("registerEmpId", UUID::class.java),
            registerEmpName = rs.getString("registerEmpName"),

            note = rs.getString("note"),

            patientId = rs.getObject("patientId", UUID::class.java),

            visitTypeName = rs.getString("visitTypeName")
        )
    }

    fun searchForSaleLine(
        searchModel: RegisterSaleLineSearch,
        pageable: Pageable,
    ): Page<RegisterSaleLineProjection> {
        val (fromDate, toDate) =
            DateTimeUtils.toDateTimeRange(
                searchModel.registerDateFromDate,
                searchModel.registerDateToDate
            )
        return registerRepository.searchForSaleLine(fromDate, toDate, searchModel, pageable)
    }

    fun searchForSaleLineService(
        searchModel: RegisterSaleLineSearch,
        pageable: Pageable,
    ): Page<RegisterSaleLineServiceProjection> {
        val (fromDate, toDate) =
            DateTimeUtils.toDateTimeRange(
                searchModel.registerDateFromDate,
                searchModel.registerDateToDate
            )
        return registerRepository.searchForSaleLineService(fromDate, toDate, searchModel, pageable)
    }

}