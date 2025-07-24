package vn.vietlife.outpatientservice.business.cls.microbiology

import org.modelmapper.ModelMapper
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderRepository
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeader
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ClsCytologyServiceTest
import vn.vietlife.outpatientservice.business.event.CytologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException

@Service
class ClsMicrobiologyServiceTestService(
    val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository,
    val clsMicrobiologyServiceTestRepository: ClsMicrobiologyServiceTestRepository,
    val modelMapper: ModelMapper
) {
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    fun onGynServicePrescribedEvent(event: CytologyPrescribedServiceEvent) {
        val serviceResultHeader = modelMapper.map(event, ClsServiceResultHeader::class.java)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.DRAFT
        clsServiceResultHeaderRepository.save(serviceResultHeader)
        val serviceTestGyn = modelMapper.map(event, ClsCytologyServiceTest::class.java)
        serviceTestGyn.serviceHeaderId = serviceResultHeader.id
        clsMicrobiologyServiceTestRepository.save(serviceTestGyn)
    }

    fun findDetailByRegisterOrderNumber(registerOrderNumber: String): ClsMicrobiologyServiceTestResponse {
        val serviceResultHeader = clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber)
            .orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        val dto = modelMapper.map(serviceResultHeader, ClsMicrobiologyServiceTestResponse::class.java)
        val serviceTestGyn =
            clsMicrobiologyServiceTestRepository.findDetailByServiceHeaderId(serviceResultHeader.id!!).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        modelMapper.map(serviceTestGyn, dto)
        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String,
        param: ClsMicrobiologyServiceTestRequest
    ): ClsMicrobiologyServiceTestResponse {
        val serviceResultHeader = clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber)
            .orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        modelMapper.map(param, serviceResultHeader)
        val serviceTestGyn =
            clsMicrobiologyServiceTestRepository.findDetailByServiceHeaderId(serviceResultHeader.id!!).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        modelMapper.map(param, serviceTestGyn)
        return findDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmResult(registerOrderNumber: String): ClsMicrobiologyServiceTestResponse {
        val serviceResultHeader = clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber)
            .orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        return findDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String): ClsMicrobiologyServiceTestResponse {
        val serviceResultHeader = clsServiceResultHeaderRepository.findByRegisterOrderNumber(registerOrderNumber)
            .orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        return findDetailByRegisterOrderNumber(registerOrderNumber)
    }


}