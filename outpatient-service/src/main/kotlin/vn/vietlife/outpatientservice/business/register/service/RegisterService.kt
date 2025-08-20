package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest.Primary
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterDetailResponse
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterProjection
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterVitalSignResponse
import vn.vietlife.outpatientservice.business.register.dto.response.projection.RegisterHistoryProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.SummaryPatientProjection
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterPolicyEntity
import vn.vietlife.outpatientservice.business.register.entity.SeqGenerateTableEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.CustomerClient
import vn.vietlife.utils.string.StringFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*


@Service
@Transactional
class RegisterService(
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
) {

    fun register(dto: RegisterRequest): RegisterEntity {
        //save patient info
        //Neu co benh nhan roi thi thoi
        val patient = if (dto.primary.id == null) {
            patientService.createPatient(dto)
        } else {
            patientService.findById(dto.primary.id!!)
        }
        //save patient relatives info
        patientRelativesService.createPatientRelatives(dto, patient.id!!)
        //save register info
        val registerEntity = RegisterEntity().apply {
            val indexSeq = getIndex()
            modelMapper.map(dto.moreInfo, this)
            this.patientId = patient.id
            this.index = indexSeq.currentSeq.toLong()
            this.code = generateCode(indexSeq)
            this.registerDate = LocalDateTime.now()
            this.siteId = requestUtils.getSiteId()
        }
        registerRepository.save(registerEntity)
        if (dto.moreInfo?.serviceId != null) {
            val registerService = registerServiceService.savePrescribedService(dto, patient, registerEntity)

            //Nếu thanh toán sau: tạo exam trạng thái chờ khám
            //Nếu không thanh toán sau: chưa tạo exam, thu phí xong mới tạo exam
            //TODO: check thêm loại service là Khám bệnh
            if (dto.moreInfo?.noFees == true) {
                examService.saveExam(dto, patient, registerEntity, registerService)
            }
        }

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
        return registerEntity
    }

    fun findById(id: UUID): RegisterEntity {
        return registerRepository.findById(id)
            .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }
    }

    fun updateRegister(id: UUID, dto: RegisterRequest): RegisterEntity {
        //save patient info
        val register = findById(id)
        val patient = patientService.updatePatient(register.patientId!!, dto)
        //save patient relatives info
        patientRelativesService.updatePatientRelatives(dto, patient.id!!)
        //save register info
        var registerEntity = RegisterEntity().apply {
            modelMapper.map(dto.moreInfo, this)
            this.patientId = register.patientId
            this.code = register.code
            this.id = register.id
        }
        registerEntity = registerRepository.save(registerEntity)

        //Sửa exam thì mới được sửa
        if (checkCanUpdateRegisterService(registerEntity)) {
            val registerService = registerServiceService.savePrescribedService(dto, patient, registerEntity)
            examService.saveExam(dto, patient, registerEntity, registerService)
        }

        //Luu chuong trinh khuyen mai, voucher,the,...
        saveRegisterPolicy(
            dto = dto,
            registerEntity = registerEntity,
        )
        return registerEntity
    }

    fun create(dto: RegisterRequest): RegisterEntity {
        val registerEntity = modelMapper.map(dto, RegisterEntity::class.java)
        registerEntity.apply {
            val indexSeq = getIndex()
            index = indexSeq.currentSeq.toLong()
            code = generateCode(indexSeq)
            registerDate = LocalDateTime.now()
        }
        return registerRepository.save(registerEntity)
    }

    fun update(id: UUID, dto: RegisterRequest): RegisterEntity {
        findById(id)
        val registerEntity = modelMapper.map(dto, RegisterEntity::class.java)
        registerEntity.apply {
            this.id = id
        }
        return registerRepository.save(registerEntity)
    }

    fun searchAll(
        searchModel: RegisterSearchModel,
        pageable: Pageable,
    ): Page<RegisterProjection> {
        return registerRepository.search(searchModel, pageable)
    }

    //Tao mã tiếp nhận
    private fun generateCode(index: SeqGenerateTableEntity): String {
        val now = LocalDate.now()
        val siteCode = "AA"
        val fixCode = "HS"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = index
        val current = index.currentSeq.toString().padStart(4, '0')
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "$fixCode.$siteCode.$dateCode.$current"
    }

    private fun getIndex(): SeqGenerateTableEntity {
        val seq = seqGenerateTableService.getByTableRegisterService()
        return seq
    }

    fun getByIdDetail(id: UUID): RegisterDetailResponse {
        val rs = RegisterDetailResponse(primary = Primary(), moreInfo = RegisterRequest.MoreInfo())
        val register = findById(id)
        val registerService = registerServiceService.findFirstByRegisterIdOrderByCreatedTime(id)
        val patient = patientService.findById(register.patientId!!).apply {
            modelMapper.map(this, rs.primary)
        }
        rs.moreInfo?.apply {
            //Bo sung
            idDocType = patient.idDocType
            passportNumber = patient.passportNumber
            idNum = patient.idNum

            idIssueDate = patient.idIssueDate
            idIssueBy = patient.idIssueBy
            idExpiredDate = patient.idExpiredDate

            ethnicId = patient.ethnicId
            religionId = patient.religionId
            careerId = patient.careerId
            workPlaceAddress = patient.workPlaceAddress

            //Tiep don
            registerDate = register.registerDate
            registerType = register.registerType
            requestType = register.requestType
            resourceVisit = register.resourceVisit
            resourceUser = register.resourceUser
            isInsurance = register.isInsurance
            insId = register.insId
            customerType = register.customerType

            reason = register.reason
            registerNote = register.registerNote
            serviceId = registerService?.serviceId
            deptServiceId = registerService?.deptService
            prioritize = register.prioritize
            priorityType = register.priorityType
            noFees = register.noFees
            priceTypeId = registerService?.typePriceId
            price = registerService?.price
        }

        registerPolicyService.getAllByRegisterId(id).forEach {
            when {
                it.getComboId() != null -> rs.combos.add(it)
                it.getVoucherId() != null -> rs.vouchers.add(it)
                it.getMemberCardId() != null -> rs.memberCards.add(it)
                it.getPromotionId() != null -> rs.promotions.add(it)
                it.getPricePolicyId() != null -> rs.pricePolicies.add(it)
            }
        }
        rs.canUpdateRegisterService = checkCanUpdateRegisterService(register)

        return rs
    }

    private fun checkCanUpdateRegisterService(register: RegisterEntity): Boolean {
        //Kham benh thi khong dc the sua
        if (register.status != ExaminationStatus.NEW) return false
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
        return registerRepository.searchRegisterVitalSign(searchParam, pageable)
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
        val combos = dto.combos.map {
            RegisterPolicyEntity(
                registerDate = LocalDate.now(),
                refId = it.comboId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.SERVICE_COMBO,
                refValue = "",
            )
        }
        val voucher = dto.vouchers.map {
            RegisterPolicyEntity(
                registerDate = LocalDate.now(),
                refId = it.voucherId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.VOUCHER,
                refValue = "",
            )
        }
        val membershipCard = dto.memberCards.map {
            RegisterPolicyEntity(
                registerDate = LocalDate.now(),
                refId = it.memberCardId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.MEMBERSHIP_CARD,
                refValue = "",
            )
        }
        val promotionProgram = dto.promotions.map {
            RegisterPolicyEntity(
                registerDate = LocalDate.now(),
                refId = it.promotionId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.PROMOTION_PROGRAM,
                refValue = "",
            )
        }
        val pricePolicies = dto.pricePolicies.map {
            RegisterPolicyEntity(
                registerDate = LocalDate.now(),
                refId = it.promotionId,
                registerId = registerEntity.id,
                typePolicy = RegisterTypePolicy.PRICE_POLICY,
                refValue = "",
            )
        }

        registerPolicyService.saveAllWithRegisterId(
            registerId = registerEntity.id!!,
            combos + voucher + membershipCard + promotionProgram + pricePolicies
        )
    }
}