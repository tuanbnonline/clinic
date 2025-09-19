package vn.vietlife.outpatientservice.business.lis.lis_test_result

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.core.constant.ServiceGroupTypeCode
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.event.*
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenTestRepository
import vn.vietlife.outpatientservice.business.lis.entity.Specimen
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenStatus
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTestStatus
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.*
import vn.vietlife.outpatientservice.business.register.exception.RegisterServiceOperationException
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.LisClient
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignRequest
import vn.vietlife.utils.feign.dto.ServiceParameterFeignRequest
import java.time.LocalDateTime

@Service
class LisTestResultService(
    private val objectMapper: ObjectMapper,
    private val lisTestResultRepository: LisTestResultRepository,
    private val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    private val lisSpecimenService: LabSpecimenService,
    private val labSpecimenTestRepository: LabSpecimenTestRepository,
    private val registerServiceRepository: RegisterServiceRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val adminClient: AdminClient,
    private val lisClient: LisClient,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val i18n: I18n
) {
    @EventListener
    fun onLisServicePrescribedEvent(event: LisPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        val prescribedServiceGroupMap = prescribedServices.groupBy { it.registerOrderId!! }
//        val serviceResultHeaders = prescribedServiceGroupMap.map { (registerOrderId, group) ->
////            val prescribedService = group.first()
////            ServiceResultHeader().apply {
////                this@apply.registerOrderId = registerOrderId
////                serviceGroupId = prescribedService.serviceGroupId
////                registerOrderNumber = prescribedService.registerOrderNumber
////                deptService = prescribedService.deptOrder
////                status = ClsServiceResultHeaderStatus.DRAFT
////            }
////        }

//        clsServiceResultHeaderService.saveAll(serviceResultHeaders)
//

//        serviceResultHeaders.associate { it.registerOrderId!! to it.id }

        val serviceIds = prescribedServices.map { it.serviceId!! }
        val serviceParameters = adminClient.getAllServiceParameterByServiceIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data.content else throw RegisterServiceOperationException(
                code = "notFound",
                message = i18n.getMessage("registerService.notFound")
            )
        }
        val serviceParameterMap = serviceParameters.groupBy { it.serviceId }

        val specimens = mutableListOf<Specimen>()
        val specimenTests = mutableListOf<SpecimenTest>()

        prescribedServiceGroupMap.forEach { (registerOrderId, group) ->
            val first = group.first()
            val sid = lisSpecimenService.getNextSid()
            val specimen = Specimen().apply {
                this.sid = sid
                this@apply.registerOrderId = registerOrderId
                patientId = first.patientId
                this.registerId = first.registerId
                //TODO: id loại mẫu bệnh phẩm trong danh mục dùng chung
                sampleType = first.serviceGroupId
                status = SpecimenStatus.NEW
                orderAt = LocalDateTime.now()
            }

            specimens.add(specimen)

            //1 service co the co nhieu chi tieu chi tiet
            group.forEach { prescribedService ->
                val sParameterByServiceId = serviceParameterMap[prescribedService.serviceId]
                if (prescribedService.testParameter) {
                    sParameterByServiceId?.forEach { sParameter ->
                        val specimenTest = SpecimenTest().apply {
                            this.sid = sid
                            serviceId = sParameter.serviceId
                            servicesCode = sParameter.servicesCode
                            parameterId = sParameter.id
                            parameterCode = sParameter.parameterCode
                            status = SpecimenTestStatus.DRAFT
                        }
                        specimenTests.add(specimenTest)
                    }
                } else {
                    val sParameter = sParameterByServiceId?.first()
                    val specimenTest = SpecimenTest().apply {
                        this.sid = sid
                        serviceId = sParameter?.serviceId
                        servicesCode = sParameter?.servicesCode
                        status = SpecimenTestStatus.DRAFT
                    }
                    specimenTests.add(specimenTest)
                }
            }
        }


        val refRangeServiceParameterRequest = specimenTests.map {
            ServiceParameterFeignRequest().apply {
                serviceId = it.serviceId
                parameterId = it.parameterId
            }
        }

        val patient =
            clsServiceResultHeaderService.findPatientDTOByRegisterOrderId(prescribedServices.first().registerOrderId!!)
        val refRangeServiceParameters = lisClient.getRefRangeServiceParameter(
            RefRangeServiceParameterFeignRequest().apply {
                age = patient.getAge()
                sex = patient.getSex()
                this.serviceParameters = refRangeServiceParameterRequest
            }
        ).run {
            if (status == HttpStatus.OK.value()) data!! else emptyList()
        }

        val serviceRefRangeMap = refRangeServiceParameters.associateBy { "${it.serviceId}${it.parameterId}" }
        specimenTests.forEach {
            val key = "${it.serviceId}${it.parameterId}"
            it.apply {
                unit = serviceRefRangeMap[key]?.unit
                referenceRange = serviceRefRangeMap[key]?.referenceRange
            }
        }


        lisSpecimenService.saveAll(specimens)
        labSpecimenTestRepository.saveAll(specimenTests)


//        val serviceResultHeaderMap = serviceResultHeaders.associate { it.registerOrderId!! to it.id }
        //val specimenMap = specimens.associate { it.registerOrderId!! to it.sid }

        //XNTT,XNHH, XNSH
        prescribedServices
            .filter {
                it.serviceGroupCode == ServiceGroupCode.XNHH.code
                        || it.serviceGroupCode == ServiceGroupCode.XNNT.code
                        || it.serviceGroupCode == ServiceGroupCode.XNSH.code
            }
//            .map {
//                val resultHeaderId = serviceResultHeaderMap[it.registerOrderId]!!
//                HBUPrescribedService(it.registerOrderId!!, resultHeaderId, specimenMap[it.registerOrderId]!!)
//            }
            .takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(HBUPrescribedServiceEvent(it))
            }

        //cytology //TBH
        prescribedServices
            .filter { it.serviceGroupCode == ServiceGroupCode.XNTBH.code }
//            .map {
//                val resultHeaderId = serviceResultHeaderMap[it.registerOrderId]!!
//                CytologyPrescribedService(resultHeaderId, it.serviceId!!)
//            }
            .takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(CytologyPrescribedServiceEvent(it))
            }


        //Pathology GPB
        prescribedServices
            .filter { it.serviceGroupCode == ServiceGroupCode.XNGPB.code }
//            .map {
//                val resultHeaderId = serviceResultHeaderMap[it.registerOrderId]!!
//                PathologyPrescribedService(resultHeaderId, it.serviceId!!)
//            }
            .takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(PathologyPrescribedServiceEvent(it))
            }

        //Microbiology VS
        prescribedServices
            .filter {
                it.serviceGroupCode == ServiceGroupCode.XNVS.code
            }
//            .map {
//                val resultHeaderId = serviceResultHeaderMap[it.registerOrderId]!!
//                MicrobiologyPrescribedService(resultHeaderId, it.serviceId!!, it.serviceGroupCode!!)
//            }
            .takeIf { it.isNotEmpty() }
            ?.also {
                eventPublisher.publishEvent(MicrobiologyPrescribedServiceEvent(it))
            }
    }

    fun findAllPrescribedServiceReception(
        sid: String, pageable: Pageable
    ): Page<PrescribedServiceReceptionResponse> {
        return registerServiceRepository.findAllPrescribedServiceReception(sid, ServiceGroupTypeCode.XN.value, pageable)
    }

    @Transactional
    fun collectSpecimen(sid: String, param: SpecimenReceptionRequest): SpecimenReceptionResponse {
        adminClient.getEmployeeById(param.collectedBy).run {
            if (this.status == HttpStatus.OK.value()) this.data else throw ValidationException(
                "collectedBy.invalid",
                "collectedBy.invalid"
            )
        }
        val specimen = lisSpecimenService.findBySid(sid)
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        specimen.collectedAt = LocalDateTime.now()

        val serviceResultHeaders = clsServiceResultHeaderService.findAllByRegisterOrderId(specimen.registerOrderId!!)
        serviceResultHeaders.forEach {
            it.status = ClsServiceResultHeaderStatus.RECEIVED
        }
        eventPublisher.publishEvent(Cls2LisEvent(sid))
        return lisSpecimenService.findSpecimenReception(sid).get()
    }


    fun searchOtherResult(searchModel: OtherTestResultSearch, pageable: Pageable): Page<OtherResultSearchResponse> {
        if (searchModel.serviceGroupCode?.isEmpty() == true)
            searchModel.serviceGroupCode = listOf(
                ServiceGroupCode.XNTBH.code, ServiceGroupCode.XNGPB.code, ServiceGroupCode.XNVS.code
            )
        return lisTestResultRepository.searchServiceResult(
            ClsServiceResultHeaderStatus.RECEIVED.name,
            searchModel,
            pageable
        )
    }

    fun searchTestHistory(
        searchModel: TestResultHistorySearch,
        pageable: Pageable
    ): Page<TestResultHistorySearchResponse> {
        return lisTestResultRepository.searchTestResultHistory(searchModel, pageable)
    }


    //Chuyen phieu chi dinh qua gui ngoai
    fun moveRegisterOrderSendOut(registerOrderNumber: String) {
        eventPublisher.publishEvent(MoveRegisterOrderSendOutEvent(registerOrderNumber))
    }

    fun searchCompleteService(
        searchModel: CompleteServiceSearch,
        pageable: Pageable
    ): Page<CompleteServiceSearchResponse> {
        return lisTestResultRepository.searchCompleteService(
            searchModel,
            ClsServiceResultHeaderStatus.COMPLETE.name,
            pageable
        )
    }

    fun searchOutService(searchModel: OutServiceSearch, pageable: Pageable): Page<OutServiceSearchResponse> {
        return lisTestResultRepository.searchOutService(searchModel, pageable)
    }

    @Transactional
    fun sendOutService(registerOrderNumber: String, param: SendOutService): SendOutServiceResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.TAKE_OUT
        eventPublisher.publishEvent(
            RegisterOrderSendOutUpdatedEvent(
                registerOrderNumber,
                param.deptSentOut!!,
                param.userSentOut!!
            )
        )
        return modelMapper.map(param, SendOutServiceResponse::class.java).apply {
            sentOutAt = LocalDateTime.now()
        }
    }

    @Transactional
    fun reportedOutService(registerOrderNumber: String, param: ReportedOutService): ReportedOutServiceResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.TAKE_IN
        serviceResultHeader.reportedAt = LocalDateTime.now()
        return ReportedOutServiceResponse(
            reportedAt = serviceResultHeader.reportedAt,
            "http://localhost:8080/sfsf.png",
            param.note
        )
    }

    @Transactional
    fun deliveryOutService(registerOrderNumber: String): DeliveryOutServiceResponse {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.TAKE_IN
        serviceResultHeader.signedBy = requestUtils.getUserId()
        serviceResultHeader.signedAt = LocalDateTime.now()
        return DeliveryOutServiceResponse(
            signedAt = serviceResultHeader.signedAt
        )
    }

}