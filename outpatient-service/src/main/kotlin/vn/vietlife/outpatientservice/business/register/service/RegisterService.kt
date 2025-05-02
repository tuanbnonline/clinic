package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.RegisterDTO
import vn.vietlife.outpatientservice.business.register.dto.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterException
import vn.vietlife.outpatientservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Service
@Transactional
class RegisterService(
    private val registerRepository: RegisterRepository,
    private val patientService: vn.vietlife.outpatientservice.business.register.service.PatientService,
    private val patientRelativesService: PatientRelativesService,
    private val modelMapper: ModelMapper,
    private val seqGenerateTableService: vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService,
    private val registerServiceService: RegisterServiceService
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
        //save register services info
        //TODO:
        saveRegisterService(dto, patient, registerEntity)
        return registerEntity
    }

    fun saveRegisterService(
        dto: RegisterDTO,
        patient: PatientEntity,
        register: RegisterEntity
    ): vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity {
        val registerServiceEntity =
            vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity().apply {
            dto.moreInfo?.let {
                servicesId = it.serviceId!!
                deptService = it.deptServiceId
                patientId = patient.id!!
                registerId = register.id!!
                //TODO: get user logged in
//        registerServiceEntity.deptOrder = id user logged in
            }
        }

        return registerServiceService.save(registerServiceEntity)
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
    ): Page<vn.vietlife.outpatientservice.business.register.dto.RegisterResponse> {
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
}