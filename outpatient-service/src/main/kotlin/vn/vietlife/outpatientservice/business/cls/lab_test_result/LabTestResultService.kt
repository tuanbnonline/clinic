package vn.vietlife.outpatientservice.business.cls.lab_test_result

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenRepository
import vn.vietlife.outpatientservice.business.cls.dto.*
import vn.vietlife.outpatientservice.business.cls.entity.SpecimenStatus
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import java.time.LocalDateTime

@Service
class LabTestResultService(
    val clsSpecimenRepository: ClsSpecimenRepository,
    val registerServiceRepository: RegisterServiceRepository,
    val modelMapper: ModelMapper
) {
    fun waitingTestSearch(searchModel: WaitingTestSearch, pageable: Pageable): Page<WaitingTestSearchResponse> {
        return clsSpecimenRepository.searchWaitingTest(searchModel, pageable)
    }

    fun findSpecimenReceptionBySid(sid: String): SpecimenReceptionResponse {
        return clsSpecimenRepository.findSpecimenReception(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }
    }

    fun findAllPrescribedServiceReception(
        registerCode: String, pageable: Pageable
    ): Page<PrescribedServiceReceptionResponse> {
        return registerServiceRepository.findAllPrescribedServiceReception(registerCode, pageable)
    }

    @Transactional
    fun collectSpecimen(sid: String, param: SpecimenReceptionRequest): SpecimenReceptionResponse {
        val specimen = clsSpecimenRepository.findBySidAndIsDeletedFalseAndIsActiveTrue(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        specimen.collectedAt = LocalDateTime.now()
        return clsSpecimenRepository.findSpecimenReception(sid).get()
    }


    fun searchOtherResult(searchModel: OtherResultSearch, pageable: Pageable): Int {
        return 1
    }

}