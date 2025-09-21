package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.cloud.client.discovery.DiscoveryClient
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.event.HBUPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.Lis2ClsTestResultEvent
import vn.vietlife.outpatientservice.business.lis.entity.HBUServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTestStatus
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenRepository
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenTestJDBCTemplate
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenTestRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.FileClient
import vn.vietlife.utils.feign.LisClient
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignRequest
import vn.vietlife.utils.feign.dto.ServiceParameterFeignRequest
import java.time.LocalDateTime

@Service
class HBUServiceTestResultService(
    private val labSpecimenService: LabSpecimenService,
    private val labSpecimenTestRepository: LabSpecimenTestRepository,
    private val labSpecimenTestJDBCTemplate: LabSpecimenTestJDBCTemplate,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val hbuServiceTestResultJDBCTemplate: HBUServiceTestResultJDBCTemplate,
    val hbuServiceTestResultRepository: HBUServiceTestResultRepository,
    val lisClient: LisClient,
    val fileClient: FileClient,
    val requestUtils: RequestUtils,
    val modelMapper: ModelMapper,
    val objectMapper: ObjectMapper,
    private val simpleDiscoveryClient: DiscoveryClient
) {
    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse> {
        return labSpecimenService.searchTestResult(searchModel, pageable)
    }

    //Tu Lis-service TRA DU LIEU ve
    @EventListener
    fun onLis2ClsTestResultEvent(event: Lis2ClsTestResultEvent) {
        val param = objectMapper.readValue(event.json, LisHbuResult::class.java)
        val serviceResultHeader = clsServiceResultHeaderService.findBySid(param.sid)
        param.testResults?.map {
            modelMapper.map(it, HBUServiceTestResult::class.java).apply {
                resultHeaderId = serviceResultHeader.id
                status = ServiceResultTestStatus.DRAFT
            }
        }?.let {
            hbuServiceTestResultRepository.saveAll(it)
        }
    }

    @EventListener
    fun onHBUPrescribedServiceEvent(event: HBUPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        val prescribedServiceGroupMap = prescribedServices.groupBy { it.registerOrderId!! }
        val serviceResultHeaders = prescribedServiceGroupMap.map { (registerOrderId, group) ->
            val prescribedService = group.first()
            ServiceResultHeader().apply {
                this@apply.registerOrderId = registerOrderId
                serviceGroupId = prescribedService.serviceGroupId
                registerOrderNumber = prescribedService.registerOrderNumber
                status = ClsServiceResultHeaderStatus.DRAFT
            }
        }
        clsServiceResultHeaderService.saveAll(serviceResultHeaders)

        serviceResultHeaders.map {
            val sid = labSpecimenService.findByRegisterOrderId(it.registerOrderId!!).sid!!
            val specimenTests = labSpecimenTestRepository.findAllBySid(sid)
            specimenTests.map { specimenTest ->
                modelMapper.map(specimenTest, HBUServiceTestResult::class.java).apply {
                    id = null
                    resultHeaderId = it.id
                    status = ServiceResultTestStatus.DRAFT
                }
            }
        }.flatMap { it }.let {
            hbuServiceTestResultRepository.saveAll(it)
        }
    }

    @Transactional
    fun saveTestResult(
        registerOrderNumber: String, param: HBUTestResultRequest, attachFiles: List<MultipartFile>?
    ) {
        val clsServiceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        try {
            modelMapper.map(param, clsServiceResultHeader)

            if (attachFiles != null) fileClient.uploadLocalMultipleFiles(
                attachFiles, clsServiceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER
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
                val hbuServiceTestResults = hbuServiceTestResultRepository.findAllByIdIn(serviceTestResultMap.keys)
                hbuServiceTestResults.forEach {
                    it.resultValue = serviceTestResultMap[it.id]?.resultValue
                }
            }

            val clsSpecimen =
                labSpecimenService.findByRegisterOrderId(clsServiceResultHeader.registerOrderId!!)

            clsSpecimen.labAnalyzerId = param.serviceTestResults?.firstOrNull()?.labAnalyzerId
        } catch (e: Exception) {
            fileClient.deleteByObjectIdAndObjectType(
                clsServiceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER
            )
            throw OperationException("saveTestResult.error", "saveTestResult.error")
        }
    }

    fun findTestResultDetailByRegisterOrderNumber(
        registerOrderNumber: String
    ): BHUTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val dto = modelMapper.map(serviceResultHeader, BHUTestResultResponse::class.java)
        val clsSpecimen = labSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.collectedAt = clsSpecimen?.collectedAt

        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    HBUTestResultAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl =
                            "http://localhost:8888/file-service/api/v1/public/file/download/path/${it.storagePath}"
                    }
                } ?: emptyList()
            }
        return dto
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String): BHUTestResultResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )

        val allConfirmed = hbuServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
        if (!allConfirmed) {
            throw OperationException("service.allConfirmed", "All service of register not confirmed")
        }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        if (serviceResultHeader.deptService == null)
            serviceResultHeader.deptService = requestUtils.getDepartmentId()
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()
        return findTestResultDetailByRegisterOrderNumber(registerOrderNumber)
    }

    @Transactional
    fun updateTestStatusServiceParameter(
        registerOrderNumber: String,
        param: HBUTestParameterRequest,
    ) {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        serviceResultHeader.deptService = requestUtils.getDepartmentId()

        val serviceParameterTestResults = param.serviceTestResults?.flatMap {
            if (it.serviceParameters == null) listOf(it)
            else it.serviceParameters!!
        } as List<HBUServiceParameterTestResult>

        val serviceTestResultMap = serviceParameterTestResults.associateBy { it.testId!! }

        val hbuServiceTestResults = hbuServiceTestResultRepository.findAllByIdIn(serviceTestResultMap.keys)

        val serviceParameters = serviceParameterTestResults.map {
            ServiceParameterFeignRequest().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
                value = it.resultValue
            }
        }
        val patient =
            clsServiceResultHeaderService.findPatientDTOByRegisterOrderId(serviceResultHeader.registerOrderId!!)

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

        val clsSpecimen = labSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)

        clsSpecimen.labAnalyzerId = param.serviceTestResults?.firstOrNull()?.labAnalyzerId

        val clsSpecimenTests = labSpecimenTestRepository.findAllBySidAndConcatServiceIdAndParameterIdIn(
            clsSpecimen.sid!!, serviceIdParameterIdList
        )
        clsSpecimenTests.forEach {
            it.resultAt = LocalDateTime.now()
            it.status = if (param.status == ServiceResultTestStatus.CONFIRM) SpecimenTestStatus.CONFIRM
            else SpecimenTestStatus.DRAFT
        }
    }

    fun findAllTestServiceParameterByRegisterOrderNumber(registerOrderNumber: String): List<HBUServiceHBUTestResult> {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )

        val tsProjections = hbuServiceTestResultJDBCTemplate.findAllProjByResultHeaderId(serviceResultHeader.id!!)

        val testResultMap = tsProjections.groupBy { tsProjection ->
            HBUServiceHBUTestResult().apply {
                modelMapper.map(tsProjection, this)
            }
        }
        val testServiceParameters = testResultMap.keys.map { key ->
            if (key.testParameter == false) key
            else {
                key.serviceParameters = testResultMap[key]?.map { projection ->
                    modelMapper.map(
                        projection, HBUServiceParameterTestResult::class.java
                    )
                }
                key.apply {
                    testId = null
                    resultValue = null
                    resultAt = null
                    referenceRange = null
                    unit = null
                    status = null
                    typeData = null
                    abnormalFlag = null
                }
            }
        }
        return testServiceParameters
    }

    @Transactional
    fun cancelResult(registerOrderNumber: String) {
        clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber).let {
            it.status = ClsServiceResultHeaderStatus.CANCEL
        }
    }
}
