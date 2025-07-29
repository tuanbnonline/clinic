package vn.vietlife.outpatientservice.business.cls.pathology

import org.modelmapper.ModelMapper
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.outpatientservice.business.cls.ServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.PathologyServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.event.PathologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.register.exception.ServiceResultHeaderNotFoundException

@Service
class PathologyServiceTestService(
    val serviceResultHeaderService: ServiceResultHeaderService,
    val clsPathologyServiceTestResultRepository: ClsPathologyServiceTestRepository,
    val modelMapper: ModelMapper
) {
    @EventListener
    fun onPathologyServicePrescribedEvent(event: PathologyPrescribedServiceEvent) {
        event.prescribedServices.map {
            modelMapper.map(event, PathologyServiceTestResult::class.java).apply {
                status = ServiceResultTestStatus.DRAFT
            }
        }.also {
            clsPathologyServiceTestResultRepository.saveAll(it)
        }
    }

    fun findDetailByRegisterOrderNumberAndServiceId(
        registerOrderNumber: String,
        serviceId: Long
    ): ClsPathologyServiceTestResponse {
        val serviceResultHeader =
            serviceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        val dto = modelMapper.map(serviceResultHeader, ClsPathologyServiceTestResponse::class.java)
        val serviceTestResult =
            clsPathologyServiceTestResultRepository.findByServiceHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            ).orElseThrow {
                ServiceResultHeaderNotFoundException(
                    "ServiceResultHeader.notFound",
                    "service result header not found"
                )
            }
        modelMapper.map(serviceTestResult, dto)
        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String,
        serviceId: Long,
        param: ClsPathologyServiceTestRequest
    ): ClsPathologyServiceTestResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        modelMapper.map(param, serviceResultHeader)
        val serviceTestResult =
            clsPathologyServiceTestResultRepository.findByServiceHeaderIdAndServiceId(
                serviceResultHeader.id!!,
                serviceId
            )
                .orElseThrow {
                    NotFoundException("serviceTestResult.notFound", "service result not found")
                }
        modelMapper.map(param, serviceTestResult)
        return findDetailByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
    }

    @Transactional
    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmResult(registerOrderNumber: String, serviceId: Long): ClsPathologyServiceTestResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED
        val serviceTestResult = clsPathologyServiceTestResultRepository.findAllByServiceHeaderIdAndServiceId(
            serviceResultHeader.id!!,
            serviceId
        ).orElseThrow {
            NotFoundException("serviceTestResult.notFound", "service result not found")
        }
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM

        return findDetailByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String): ClsPathologyServiceTestResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        val allConfirmed = clsPathologyServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        return ClsPathologyServiceTestResponse()
    }


}