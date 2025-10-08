package vn.vietlife.paraclinicalservice.business.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.paraclinicalservice.business.dto.request.SurgeryProcedureResultRequest
import vn.vietlife.paraclinicalservice.business.dto.response.SurgeryProcedureResultResponse
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcedure
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultHeaderException
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultProcedureException
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultProcedureNotFoundException
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultProcedureRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.FileClient
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional
class ServiceResultProcedureService(
    private val serviceResultHeaderService: ServiceResultHeaderService,
    private val serviceResultProcedureRepository: ServiceResultProcedureRepository,
    private val serviceResultProcUserService: ServiceResultProcUserService,
    private val requestUtils: RequestUtils,
    private val fileClient: FileClient,
    private val outpatientClient: OutpatientClient,
) {

    fun getById(id: UUID): ServiceResultProcedure {
        return serviceResultProcedureRepository.findById(id)
            .orElseThrow { ServiceResultProcedureException("notFound", "Can not find service result procedure") }
    }

    fun getByResultHeader(id: UUID): ServiceResultProcedure {
        return serviceResultProcedureRepository.findById(id)
            .orElseThrow { ServiceResultProcedureException("notFound", "Can not find service result procedure") }
    }

    fun getByRegisterServiceId(registerServiceId: UUID): ServiceResultProcedure? {
        return serviceResultProcedureRepository.findByRegisterServiceId(registerServiceId)
    }

    fun getByRegisterServiceIdDetail(registerServiceId: UUID): SurgeryProcedureResultResponse? {
        val general = serviceResultProcedureRepository.findByRegisterServiceIdDetail(registerServiceId)
        val users =
            general?.let { serviceResultProcUserService.findByServiceResultProcUserId(it.getId()) }
                ?: mutableListOf()
        val attachment =
            general?.getId()?.let {
                try {
                    fileClient.getByObjectIdAndObjectType(it, ObjectType.SERVICE_RESULT_PROCEDURE).run {
                        if (status == HttpStatus.OK.value()) data else emptyList()
                    }
                } catch (e: Exception) {
                    null
                }
            }
        return SurgeryProcedureResultResponse(
            general = general,
            users = users,
            attachment = attachment?.firstOrNull()
        )
    }

    fun getByResultHeaderIdDetail(resultHeaderId: UUID): ServiceResultProcedure {
        return serviceResultProcedureRepository.findFirstByResultHeaderId(resultHeaderId)
            ?: throw ServiceResultProcedureNotFoundException("notFound", "Không tìm thấy kết quả thủ thuật")
    }

    fun createSurgeryProcedureResult(request: SurgeryProcedureResultRequest): ServiceResultHeader {

        return if (request.general != null) {
            val general = request.general!!
            val registerService = outpatientClient.findRegisterServiceById(general.registerServiceId).run {
                if (status == HttpStatus.OK.value()) {
                    data
                } else null
            }
            if (getByRegisterServiceId(general.registerServiceId) != null) throw ServiceResultHeaderException(
                "existed",
                "Đã có thông tin chung không thể tiếp tục lưu"
            )
            //Save result header
            val resultHeader = serviceResultHeaderService.createServiceResultHeader(
                request.toServiceResultHeader().apply {
                    reportedAt = LocalDateTime.now()
                    serviceGroupId = registerService?.serviceGroupId

                }, ServiceType.PTTT
            )


            //save result procedure
            val serviceResultProcedure = ServiceResultProcedure(
                resultHeaderId = resultHeader.id,
                serviceDetailId = registerService?.serviceId,
                startTime = general.startTime,
                endTime = general.endTime,
                anesthesiaType = general.anesthesiaTypeId,
                practiceMethod = general.practiceMethodId,
                summary = general.summary,
                resultConclusion = general.resultConclusion,
            )
            serviceResultProcedureRepository.save(serviceResultProcedure)

            //save result proc user
            serviceResultProcUserService.deleteAllByServiceResultProcId(serviceResultProcedure.id!!)
            serviceResultProcUserService.saveAll(request.users.map {
                it.toServiceProcUser(
                    serviceResultProcId = serviceResultProcedure.id!!,
                    serviceDetailId = general.registerServiceId,
                    serviceOrderId = general.registerOrderId
                )
            })
            //Xu li file

            if (general.reportFile != null) {
                try {
                    val responseFile = fileClient.uploadLocalSingleFile(
                        general.reportFile!!,
                        serviceResultProcedure.id!!,
                        ObjectType.SERVICE_RESULT_PROCEDURE
                    )
                } catch (e: Exception) {
                    println(e)
                }
            }

            resultHeader
        } else {
            throw ServiceResultHeaderException("generalInfoNull", "Thông tin chung không tồn tại")
        }
    }

    fun confirmAndSaveSurgeryProcedureResult(request: SurgeryProcedureResultRequest) {
        val resultHeader = createSurgeryProcedureResult(request)
        resultHeader.apply {
            signedAt = LocalDateTime.now()
            signedBy = requestUtils.getEmployeeId()
        }
        serviceResultHeaderService.save(resultHeader)
    }

    fun confirmSurgeryProcedureResult(id: UUID, request: SurgeryProcedureResultRequest) {
        getById(id).run {
            serviceResultHeaderService.getById(this.resultHeaderId!!).apply {
                signedAt = LocalDateTime.now()
                signedBy = requestUtils.getEmployeeId()
                serviceResultHeaderService.save(this)

            }
        }

    }

    fun updateSurgeryProcedureResult(id: UUID, request: SurgeryProcedureResultRequest) {

        //Xu li file
    }
}