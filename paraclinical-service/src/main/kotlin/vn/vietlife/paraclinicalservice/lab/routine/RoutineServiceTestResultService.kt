package vn.vietlife.paraclinicalservice.lab.routine

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.outpatient.SpecimenTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.entity.RoutineServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.Lis2LabTestResultEvent
import vn.vietlife.paraclinicalservice.lab.event.RoutinePrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestRepository

import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.FileClient
import vn.vietlife.utils.feign.LisClient
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignRequest
import vn.vietlife.utils.feign.dto.ServiceParameterFeignRequest
import java.time.LocalDateTime
import java.util.*

@Service
class RoutineServiceTestResultService(
    private val specimenService: SpecimenService,
    private val specimenTestRepository: SpecimenTestRepository,
    private val eventPublisher: ApplicationEventPublisher,
    val labServiceResultHeaderService: LabServiceResultHeaderService,
    val routineServiceTestResultJDBCTemplate: RoutineServiceTestResultJDBCTemplate,
    val routineServiceTestResultRepository: RoutineServiceTestResultRepository,
    val lisClient: LisClient,
    val fileClient: FileClient,
    val requestUtils: RequestUtils,
    val modelMapper: ModelMapper,
    val objectMapper: ObjectMapper,
) {
    fun searchTestResult(searchModel: RoutineTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse> {
        return specimenService.searchTestResult(searchModel, pageable)
    }

    //Tu Lis-service TRA DU LIEU ve
    @EventListener
    fun onLis2ClsTestResultEvent(event: Lis2LabTestResultEvent) {
        val param = objectMapper.readValue(event.json, LisRoutineResult::class.java)
        //1 barcode co nhieu test, 1 test service lai in rieng nhieu phieu ket qua
        val serviceResultHeaderIds = labServiceResultHeaderService.findAllResultHeaderIdByBarcode(param.barcode)
        val hbuServiceTestResults = routineServiceTestResultRepository.findAllByResultHeaderIdIn(serviceResultHeaderIds)
        val paramMap = param.testResults?.associateBy { it.parameterId }
        hbuServiceTestResults.forEach { entity ->
            paramMap?.get(entity.parameterId)?.let {
                modelMapper.map(it, entity)
            }

        }
        routineServiceTestResultRepository.saveAll(hbuServiceTestResults)
    }

    @EventListener
    fun onHBUPrescribedServiceEvent(event: RoutinePrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        val resultHeaderIdMap = prescribedServices.associate { it.serviceId to it.resultHeaderId }
        prescribedServices.groupBy { it.separatePrint }.forEach {

        }
        prescribedServices.groupBy { it.separatePrint }.map { entry ->
            // Khi đã gom nhóm thì tạo ra 2 List<SpecimenTest> -> 1 list separatePrint=true & 1 list separatePrint=false
//            val separatePrint = entry.key
            val group = entry.value
            val concatSidAndServiceIdList = group.map { "${it.sid}${it.serviceId}" }
            specimenTestRepository.findAllByConcatSidAndServiceIdIn(concatSidAndServiceIdList)
        }.flatMap { it }
            .map { specimenTest ->
                modelMapper.map(specimenTest, RoutineServiceTestResult::class.java).apply {
                    id = null
                    resultHeaderId = resultHeaderIdMap[specimenTest.serviceId]
                    status = ServiceResultTestStatus.DRAFT
                }
            }
            .let {
                routineServiceTestResultRepository.saveAll(it)
            }
    }

    @Transactional
    fun saveTestResult(
        resultHeaderId: UUID, param: RoutineTestResultRequest, attachFiles: List<MultipartFile>?
    ) {
        val serviceResultHeader = labServiceResultHeaderService.findById(resultHeaderId)
        try {
            modelMapper.map(param, serviceResultHeader)
            serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT

            if (attachFiles != null) fileClient.uploadLocalMultipleFiles(
                attachFiles, serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER
            ).run {
                if (status != HttpStatus.OK.value()) throw OperationException(
                    "upload.file.error", "upload.file.error"
                )
            }

            val serviceTestResultParams = param.serviceTestResults?.flatMap {
                if (it.serviceParameters == null) listOf(it)
                else it.serviceParameters!!
            }!!

            val serviceTestResultMap = serviceTestResultParams.filter {
                it.status != ServiceResultTestStatus.CONFIRM.name && it.resultValue != null
            }.associateBy { it.testId!! }

            if (serviceTestResultMap.keys.isNotEmpty()) {
                val hbuServiceTestResults = routineServiceTestResultRepository.findAllByIdIn(serviceTestResultMap.keys)
                hbuServiceTestResults.forEach {
                    it.resultValue = serviceTestResultMap[it.id]?.resultValue
                }
            }

            val clsSpecimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)

            clsSpecimen.labAnalyzerId = param.serviceTestResults?.firstOrNull()?.labAnalyzerId
        } catch (e: Exception) {
            fileClient.deleteByObjectIdAndObjectType(
                serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER
            )
            throw OperationException("saveTestResult.error", "saveTestResult.error")
        }
    }

    fun findTestResultDetailByResultHeaderId(
        resultHeaderId: UUID
    ): RoutineTestResultDetailResponse {
        val serviceResultHeader = labServiceResultHeaderService.findById(
            resultHeaderId
        )
        val dto = modelMapper.map(serviceResultHeader, RoutineTestResultDetailResponse::class.java)
        dto.resultHeaderId = serviceResultHeader.id
        val clsSpecimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.collectedAt = clsSpecimen.collectedAt
        dto.sampleTypeName = specimenService.findSampleTypeNameByCategoryId(clsSpecimen.sampleType!!)
        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    RoutineTestResultAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl
                    }
                } ?: emptyList()
            }
        return dto
    }

    @Transactional
    fun deliveryResult(resultHeaderId: UUID) {
        val serviceResultHeader = labServiceResultHeaderService.findById(resultHeaderId)

        val allConfirmed = routineServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "Tất cả các chỉ tiêu chi tiết cần được xác nhận.")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        if (serviceResultHeader.deptService == null) serviceResultHeader.deptService =
            requestUtils.getDepartmentId()
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()

//        if (serviceResultHeader.registerServiceId == null) eventPublisher.publishEvent(
//            RegisterOrderExecutedEvent(
//                serviceResultHeader.registerOrderId!!
//            )
//        )
//        else eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerServiceId!!))
    }

    @Transactional
    fun updateTestStatusServiceParameter(
        resultHeaderId: UUID,
        param: RoutineTestParameterRequest,
    ) {
        val serviceResultHeader = labServiceResultHeaderService.findById(
            resultHeaderId
        )
        serviceResultHeader.deptService = requestUtils.getDepartmentId()

        val serviceParameterTestResults = param.serviceTestResults.flatMap {
            if (it.serviceParameters == null) listOf(it)
            else it.serviceParameters!!
        }

        val serviceTestResultMap = serviceParameterTestResults.associateBy { it.testId!! }

        val hbuServiceTestResults = routineServiceTestResultRepository.findAllByIdIn(serviceTestResultMap.keys)

        val serviceParameters = serviceParameterTestResults.map {
            ServiceParameterFeignRequest().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                value = it.resultValue
            }
        }
        val patient =
            labServiceResultHeaderService.findPatientDTOByRegisterOrderId(serviceResultHeader.registerOrderId!!)

        val serviceRefRanges = lisClient.getRefRangeServiceParameter(
            RefRangeServiceParameterFeignRequest().apply {
                age = patient.getAge()
                sex = patient.getSex()
                this.serviceParameters = serviceParameters
            }).run {
            if (status == HttpStatus.OK.value()) data!! else emptyList()
        }

        val serviceRefRangeMap = serviceRefRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        hbuServiceTestResults.forEach {
            val key = "${it.serviceId}${it.parameterId}"
            it.apply {
                resultValue = serviceTestResultMap[it.id]?.resultValue
                status = param.status
                abnormalFlag = serviceRefRangeMap[key]?.abnormalFlag
            }
        }

        val serviceIdParameterIdList = serviceParameterTestResults.map {
            if (it.parameterId != null) "${it.serviceId}${it.parameterId}"
            else it.serviceId.toString()
        }

        val clsSpecimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)

        clsSpecimen.labAnalyzerId = param.serviceTestResults.firstOrNull()?.labAnalyzerId

        val clsSpecimenTests = specimenTestRepository.findAllBySidAndConcatServiceIdAndParameterIdIn(
            clsSpecimen.sid!!, serviceIdParameterIdList
        )
        clsSpecimenTests.forEach {
            it.resultAt = LocalDateTime.now()
            it.status = if (param.status == ServiceResultTestStatus.CONFIRM) SpecimenTestStatus.CONFIRM
            else SpecimenTestStatus.DRAFT
        }
    }

    fun findAllTestServiceParameterByResultHeaderId(resultHeaderId: UUID): List<RoutineTestResultResponse> {
        val serviceResultHeader = labServiceResultHeaderService.findById(
            resultHeaderId
        )
        val serviceParameterTestResults =
            routineServiceTestResultJDBCTemplate.findAllByResultHeaderId(serviceResultHeader.id!!)

        val serviceParameterTestResultMap = serviceParameterTestResults.groupBy { it.serviceId }

        val dto = serviceParameterTestResultMap.map { (serviceId, items) ->
            val head = items.first()
            if (head.testParameter == false) {
                head
            } else {
                val testResult = RoutineTestResultResponse(
                    serviceId = head.serviceId,
                    serviceCode = head.serviceCode,
                    serviceName = head.serviceName,
                    labAnalyzerId = head.labAnalyzerId,
                    testParameter = head.testParameter,
                    serviceParameters = items
                )
                testResult.serviceParameters?.forEach {
                    it.apply {
                        testParameter = false
                        this@apply.serviceId = null
                        serviceCode = null
                        serviceName = null
                    }
                }
                testResult
            }
        }

        return dto
    }

    @Transactional
    fun cancelResult(resultHeaderId: UUID) {
        labServiceResultHeaderService.findById(resultHeaderId).status = ClsServiceResultHeaderStatus.CANCEL
    }
}
