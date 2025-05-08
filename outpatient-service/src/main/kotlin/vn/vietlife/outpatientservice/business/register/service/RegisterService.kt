package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.constants.ExaminationDocType
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterDTO
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterException
import vn.vietlife.outpatientservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.utils.string.StringFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Service
@Transactional
class RegisterService(
    private val registerRepository: RegisterRepository,
    private val patientService: PatientService,
    private val patientRelativesService: PatientRelativesService,
    private val modelMapper: ModelMapper,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val registerServiceRepository: RegisterServiceRepository,
    private val examRepository: ExamRepository
) {

    fun register(dto: RegisterDTO): RegisterEntity {
        //save patient info
        if (dto.primary == null) throw RegisterException("patientNull", "patient must not be null")
        val patient = patientService.createPatient(dto)
        //save patient relatives info
        patientRelativesService.createPatientRelatives(dto, patient.id!!)
        //save register info
        var registerEntity = RegisterEntity().apply {
            modelMapper.map(dto.moreInfo, this)
            this.patientId = patient.id
            this.code = generateCode()
//            this.registerDate = LocalDate.now()
        }
        registerEntity = registerRepository.save(registerEntity)
        val registerService = saveRegisterService(dto, patient, registerEntity)
        saveExam(dto, patient, registerEntity, registerService)
        return registerEntity
    }

    fun saveRegisterService(
        registerDTO: RegisterDTO,
        patient: PatientEntity,
        register: RegisterEntity
    ): RegisterServiceEntity {
        val registerServiceEntity =
            RegisterServiceEntity().apply {
                registerDTO.moreInfo?.let {
                    serviceId = it.serviceId!!
                    deptService = it.deptServiceId
                    patientId = patient.id!!
                    registerId = register.id!!
                    //TODO: get user logged in
//        registerServiceEntity.deptOrder = id user logged in
                }
            }

        return registerServiceRepository.save(registerServiceEntity)
    }

    fun saveExam(
        registerDTO: RegisterDTO,
        patient: PatientEntity,
        register: RegisterEntity,
        registerService: RegisterServiceEntity
    ): ExamEntity {
        val examEntity =
            ExamEntity().apply {
//                siteId =
                registerId = register.id
                patientId = patient.id
                serviceId = registerService.serviceId
                deptId = registerService.deptService
//                doctorId =
                examNumber = register.code + "-1"
                examDocType = ExaminationDocType.PRIMARY
                examDate = LocalDate.now()
                examTime = LocalDateTime.now()
                examStatus = ExaminationStatus.NEW
            }
        return examRepository.save(examEntity)
    }

    fun findById(id: Long): RegisterEntity {
        return registerRepository.findById(id)
            .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }
    }

    fun create(dto: RegisterDTO): RegisterEntity {
        val registerEntity = modelMapper.map(dto, RegisterEntity::class.java)
        registerEntity.apply {
            code = generateCode()
            registerDate = LocalDateTime.now()
        }
        return registerRepository.save(registerEntity)
    }

    fun update(id: Long, dto: RegisterDTO): RegisterEntity {
        findById(id)
        val registerEntity = modelMapper.map(dto, RegisterEntity::class.java)
        registerEntity.apply {
            this.id = id
        }
        return registerRepository.save(registerEntity)
    }

    fun searchAll(
        searchModel: RegisterSearchModel,
        pageable: Pageable
    ): Page<RegisterResponse> {
        return registerRepository.search(searchModel, pageable)
    }


    private fun generateCode(): String {
        val now = LocalDate.now()
        val siteCode = "AA"
        val fixCode = "TN"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = seqGenerateTableService.getByTableRegister()
        val current = seq.currentSeq.toString().padStart(4, '0')
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "$fixCode.$siteCode.$dateCode.$current"
    }

    fun findByCodeLike(code: String) = registerRepository.findByCodeLikeIgnoreCase(StringFormat.addWildcards(code))
}