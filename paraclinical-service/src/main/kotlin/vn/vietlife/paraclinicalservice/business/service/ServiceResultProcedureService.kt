package vn.vietlife.paraclinicalservice.business.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.dto.projection.RegisterServiceProjection
import vn.vietlife.paraclinicalservice.business.dto.request.SurgeryProcedureResultRequest
import vn.vietlife.paraclinicalservice.business.dto.response.SurgeryProcedureResultResponse
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcUser
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcedure
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultHeaderException
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultProcedureException
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultProcedureNotFoundException
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultProcedureRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.request.CategorySearchModel
import vn.vietlife.utils.feign.dto.response.CategoryFeignResponseDTO
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import java.time.LocalDate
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
    private val adminClient: AdminClient,
) {

    fun getById(id: UUID): ServiceResultProcedure {
        return serviceResultProcedureRepository.findById(id)
            .orElseThrow { ServiceResultProcedureException("notFound", "Can not find service result procedure") }
    }

    private fun getRegisterServiceById(id: UUID): RegisterServiceProjection {
        return serviceResultProcedureRepository.getRegisterServiceById(id)
            ?: throw ServiceResultProcedureException("notFound", "Can not find register service")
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
        val users = serviceResultProcUserService.findByRegisterServiceId(registerServiceId) ?: mutableListOf()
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
        val rs = createCommon(request, ClsServiceResultHeaderStatus.PENDING_CONFIRMATION)
        request.general?.let {
            outpatientClient.changeStatusRegisterService(
                it.registerServiceId,
                RegisterServiceStatus.PENDING_CONFIRMATION
            )
        }
        return rs
    }

    fun confirmAndSaveSurgeryProcedureResult(request: SurgeryProcedureResultRequest) {
        val resultHeader = createCommon(request, ClsServiceResultHeaderStatus.PENDING_RESULT)
        val general = request.general
        resultHeader.apply {
            reportedBy = general?.reportedById
            reportedAt = LocalDateTime.now()
        }
        serviceResultHeaderService.save(resultHeader)
        request.general?.let {
            outpatientClient.changeStatusRegisterService(
                it.registerServiceId,
                RegisterServiceStatus.PENDING_RESULT
            )
        }

    }

    fun confirmSurgeryProcedureResult(id: UUID, request: SurgeryProcedureResultRequest) {
        getById(id).run {
            serviceResultHeaderService.getById(this.resultHeaderId!!).apply {
                reportedBy = request.general?.reportedById
                reportedAt = LocalDateTime.now()
                status = ClsServiceResultHeaderStatus.PENDING_RESULT
                serviceResultHeaderService.save(this)

            }
        }
        request.general?.let {
            outpatientClient.changeStatusRegisterService(
                it.registerServiceId,
                RegisterServiceStatus.PENDING_RESULT
            )
        }
    }

    fun updateSurgeryProcedureResult(id: UUID, request: SurgeryProcedureResultRequest): ServiceResultProcedure {
        val existedProcedure = updateCommon(request, id)
        request.general?.let {
            outpatientClient.changeStatusRegisterService(
                it.registerServiceId,
                RegisterServiceStatus.PENDING_CONFIRMATION
            )
        }

        return existedProcedure
    }

    private fun updateCommon(
        request: SurgeryProcedureResultRequest,
        id: UUID,
    ): ServiceResultProcedure {
        serviceResultHeaderService.getByRegisterServiceId(request.general!!.registerServiceId).apply {
            registerServiceId = request.general?.registerServiceId
            deptService = request.general?.deptServiceId
            practiceMethod = request.general?.practiceMethodId
            serviceResultHeaderService.save(this)
        }

        val general = request.general
            ?: throw ServiceResultHeaderException("generalInfoNull", "Thông tin chung không tồn tại")

        getRegisterServiceById(id).run {
            if (status == RegisterServiceStatus.RELEASE_RESULTS) {
                throw ServiceResultHeaderException(
                    "released",
                    "Đã trả kết quả, không cho phép chỉnh sửa"
                )
            }
        }


        val existedProcedure = getById(id)

        existedProcedure.apply {
            startTime = general.startTime
            endTime = general.endTime
            anesthesiaType = general.anesthesiaTypeId
            practiceMethod = general.practiceMethodId
            summary = general.summary
            resultConclusion = general.resultConclusion

        }

        serviceResultProcedureRepository.save(existedProcedure)

        serviceResultProcUserService.deleteAllByServiceDetailId(existedProcedure.serviceDetailId!!)

        serviceResultProcUserService.saveAll(
            request.users.map {
                it.toServiceProcUser(
                    serviceResultProcId = existedProcedure.id!!,
                    serviceDetailId = general.registerServiceId,
                    serviceOrderId = general.registerOrderId
                )
            }
        )
        when (general.deleteFile) {
            true -> fileClient.deleteByObjectIdAndObjectType(existedProcedure.id!!, ObjectType.SERVICE_RESULT_PROCEDURE)
            false -> if (general.reportFile != null) fileClient.editSingleFile(
                general.reportFile!!,
                existedProcedure.id!!,
                ObjectType.SERVICE_RESULT_PROCEDURE
            )
        }
        return existedProcedure
    }


    fun cancelConfirmSurgeryProcedureResult(id: UUID) {
        getById(id).run {
            serviceResultHeaderService.getById(this.resultHeaderId!!).apply {
                signedAt = null
                signedBy = null
                status = ClsServiceResultHeaderStatus.PENDING_CONFIRMATION
                serviceResultHeaderService.save(this)
            }
        }
        getRegisterServiceById(id).run {
            outpatientClient.changeStatusRegisterService(this.id, RegisterServiceStatus.PENDING_CONFIRMATION)
        }
    }

    fun createTempSurgeryProcedureResult(request: SurgeryProcedureResultRequest): ServiceResultHeader {
        val rs = createCommon(request, ClsServiceResultHeaderStatus.DRAFT)
        request.general?.let {
            outpatientClient.changeStatusRegisterService(
                it.registerServiceId,
                RegisterServiceStatus.EXECUTING
            )
        }
        return rs
    }

    fun updateTempSurgeryProcedureResult(id: UUID, request: SurgeryProcedureResultRequest): ServiceResultProcedure {
        val rs = updateCommon(request, id)
        request.general?.let {
            outpatientClient.changeStatusRegisterService(
                it.registerServiceId,
                RegisterServiceStatus.EXECUTING
            )
        }
        return rs
    }

    fun releaseResult(id: UUID): RegisterServiceProjection {
        return getRegisterServiceById(id).apply {

            serviceResultHeaderService.getById(this.serviceResultHeader).apply {
                signedAt = LocalDateTime.now()
                signedBy = requestUtils.getEmployeeId()
                status = ClsServiceResultHeaderStatus.COMPLETE
            }

            outpatientClient.changeStatusRegisterService(
                this.id,
                status = RegisterServiceStatus.RELEASE_RESULTS
            )
        }

    }

    fun cancelConfirmExecute(registerServiceId: UUID): RegisterServiceFeignResponse? {
        val proc = getByRegisterServiceId(registerServiceId)?.run {
            if (this.startTime != null)
                this.startTime = null
            serviceResultProcedureRepository.save(this)
        }
        proc?.resultHeaderId?.let {
            val header = serviceResultHeaderService.getById(it)
            header.status = ClsServiceResultHeaderStatus.PENDING_EXECUTION
            serviceResultHeaderService.save(header)
        }

        return outpatientClient.changeStatusRegisterService(
            registerServiceId,
            status = RegisterServiceStatus.PENDING_EXECUTION,
            startTime = null,
            setStartTime = true
        ).takeIf { it.status == HttpStatus.OK.value() }
            ?.data

    }

    fun confirmExecute(registerServiceId: UUID): RegisterServiceFeignResponse? {
        val proc = getByRegisterServiceId(registerServiceId)?.run {
            if (this.startTime != null)
                this.startTime = LocalDateTime.now()
            procedureDatetime = LocalDate.now()

            serviceResultProcedureRepository.save(this)
        }
        proc?.resultHeaderId?.let {
            val header = serviceResultHeaderService.getById(it)
            header.status = ClsServiceResultHeaderStatus.PROCESSING
            serviceResultHeaderService.save(header)
        }

        return outpatientClient.changeStatusRegisterService(
            registerServiceId,
            status = RegisterServiceStatus.EXECUTING,
            startTime = LocalDateTime.now(),
            setStartTime = true
        ).takeIf { it.status == HttpStatus.OK.value() }
            ?.data
    }

    private fun createCommon(
        request: SurgeryProcedureResultRequest,
        headerStatus: ClsServiceResultHeaderStatus
    ): ServiceResultHeader {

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
                    serviceGroupId = registerService?.serviceGroupId
                    status = headerStatus
                    registerOrderNumber = registerService?.registerOrderNumber
                    registerOrderId = registerService?.registerOrderId
                }, ServiceType.PTTT
            )

            //save result procedure
            val serviceResultProcedure = ServiceResultProcedure(
                resultHeaderId = resultHeader.id,
                serviceDetailId = general.registerServiceId,
                startTime = general.startTime,
                endTime = general.endTime,
                anesthesiaType = general.anesthesiaTypeId,
                practiceMethod = general.practiceMethodId,
                summary = general.summary,
                resultConclusion = general.resultConclusion,
                patientId = registerService?.patientId,
                procedureDatetime = LocalDate.now(),
            )
            serviceResultProcedureRepository.save(serviceResultProcedure)

            //save result proc user
            serviceResultProcUserService.deleteAllByServiceDetailId(general.registerServiceId)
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

    fun createPrimaryDoctor(registerServiceId: UUID, doctorId: UUID): ServiceResultProcUser {
        return serviceResultProcUserService.save(
            ServiceResultProcUser(
                serviceDetailId = registerServiceId,
                employeeId = doctorId,
                roleId = getPrimaryDoctorCategoryId().id
            )
        )
    }

    fun getPrimaryDoctorCategoryId(): CategoryFeignResponseDTO {
        return adminClient.search(
            searchModel = CategorySearchModel(
                groupCode = CategoryGroupCode.SURGERY_ROLE.code,
                code = FixedCategoryCode.PRIMARY_DOCTOR.code,
            ), 1, 0
        ).takeIf {
            it.status == HttpStatus.OK.value()
        }?.data?.content?.firstOrNull()
            ?: throw IllegalStateException("Không tìm thấy id cho danh mục bác sĩ chính")
    }


}