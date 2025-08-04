package vn.vietlife.outpatientservice.business.lis.lis_test_result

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
import vn.vietlife.outpatientservice.business.event.*
import vn.vietlife.outpatientservice.business.lis.LisServiceResultHeaderService
import vn.vietlife.outpatientservice.business.lis.LisSpecimenService
import vn.vietlife.outpatientservice.business.lis.LisSpecimenTestRepository
import vn.vietlife.outpatientservice.business.lis.entity.*
import vn.vietlife.outpatientservice.business.register.exception.RegisterServiceOperationException
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDateTime

@Service
class LisTestResultService(
    private val lisTestResultRepository: LisTestResultRepository,
    private val lisServiceResultHeaderService: LisServiceResultHeaderService,
    private val lisSpecimenService: LisSpecimenService,
    private val lisSpecimenTestRepository: LisSpecimenTestRepository,
    private val registerServiceRepository: RegisterServiceRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val adminClient: AdminClient,
    private val modelMapper: ModelMapper,
    private val i18n: I18n
) {
    @EventListener
    fun onLisServicePrescribedEvent(event: LisPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices

        if (prescribedServices.isEmpty())
            return

        val prescribedServiceGroupMap = prescribedServices.groupBy { it.registerOrderId!! }
        val serviceResultHeaders = prescribedServiceGroupMap.map { (registerOrderId, group) ->
            val prescribedService = group.first()
            ServiceResultHeader().apply {
                this@apply.registerOrderId = registerOrderId
                serviceGroupId = prescribedService.serviceGroupId
                registerOrderNumber = prescribedService.registerOrderNumber
                deptOrder = prescribedService.deptOrder
                status = ClsServiceResultHeaderStatus.DRAFT
            }
        }

        lisServiceResultHeaderService.saveAll(serviceResultHeaders)


        val serviceIds = prescribedServices.map { it.serviceId!! }
        val serviceParameters = adminClient.getAllServiceParameterByServiceIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data else throw RegisterServiceOperationException(
                code = "notFound",
                message = i18n.getMessage("registerService.notFound")
            )
        }
        val serviceParameterMap = serviceParameters!!.groupBy { it.serviceId }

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
                sampleType = first.serviceGroupId
                status = SpecimenStatus.NEW
                orderAt = LocalDateTime.now()
                //TODO:orderBy Miss
            }
            specimens.add(specimen)

            //1 service co nhieu chi tieu chi tiet
            group.forEach { prescribedService ->
                if (prescribedService.testParameter) {
                    val sParameterByServiceId = serviceParameterMap[prescribedService.serviceId]
                    sParameterByServiceId?.forEach { sParameters ->
                        val specimenTest = SpecimenTest().apply {
                            this.sid = sid
                            serviceId = sParameters.serviceId
                            serviceCode = sParameters.serviceCode
                            parameterId = sParameters.id
                            parameterCode = sParameters.parameterCode
                            status = SpecimenTestStatus.DRAFT
                        }
                        specimenTests.add(specimenTest)
                    }
                } else {
                    val specimenTest = SpecimenTest().apply {
                        this.sid = sid
                        serviceId = prescribedService.serviceId
                        serviceCode = prescribedService.serviceCode
                        status = SpecimenTestStatus.DRAFT
                    }
                    specimenTests.add(specimenTest)
                }
            }
        }

        lisSpecimenService.saveAll(specimens)
        lisSpecimenTestRepository.saveAll(specimenTests)

        //XU LY NHUNG NHOM SAU
        //'XNHH','XNNT','XNSH','XNGPB','XNVS','XNTBH'

        val serviceResultHeaderMap = serviceResultHeaders.associate { it.registerOrderNumber!! to it.id }

        //cytology //TBH
        prescribedServices
            .filter { it.serviceGroupCode == ServiceGroupCode.XNTBH.code }
            .map {
                val serviceHeaderId = serviceResultHeaderMap[it.registerOrderNumber]!!
                CytologyPrescribedService(serviceHeaderId, it.serviceId!!)
            }.let {
                eventPublisher.publishEvent(CytologyPrescribedServiceEvent(it))
            }


        //Pathology GPB
        prescribedServices
            .filter { it.serviceGroupCode == ServiceGroupCode.XNGPB.code }
            .map {
                val serviceHeaderId = serviceResultHeaderMap[it.registerOrderNumber]!!
                PathologyPrescribedService(serviceHeaderId, it.serviceId!!)
            }.let {
                eventPublisher.publishEvent(PathologyPrescribedServiceEvent(it))
            }

        val microbiologyServiceGroupCodes = setOf(
            ServiceGroupCode.XNVS.code,
            ServiceGroupCode.XNVS_STN.code,
            ServiceGroupCode.XNVS_NCDD.code,
            ServiceGroupCode.XNVS_KSD.code
        )
        //Microbiology VS
        prescribedServices
            .filter {
                it.serviceGroupCode in microbiologyServiceGroupCodes
            }
            .map {
                val serviceHeaderId = serviceResultHeaderMap[it.registerOrderNumber]!!
                MicrobiologyPrescribedService(serviceHeaderId, it.serviceId!!, it.serviceGroupCode!!)
            }
            .takeIf { it.isNotEmpty() }
            ?.also {
                eventPublisher.publishEvent(MicrobiologyPrescribedServiceEvent(it))
            }
    }

    val serviceGroupCodes = listOf(
        ServiceGroupCode.XNSH.code,
        ServiceGroupCode.XNNT.code,
        ServiceGroupCode.XNHH.code,
        ServiceGroupCode.XNTBH.code,
        ServiceGroupCode.XNGPB.code,
        ServiceGroupCode.XNVS.code,
        ServiceGroupCode.XNVS_STN.code,
        ServiceGroupCode.XNVS_NCDD.code,
        ServiceGroupCode.XNVS_KSD.code
    )

    fun findAllPrescribedServiceReception(
        sid: String, pageable: Pageable
    ): Page<PrescribedServiceReceptionResponse> {
        return registerServiceRepository.findAllPrescribedServiceReception(sid, serviceGroupCodes, pageable)
    }

    @Transactional
    fun collectSpecimen(sid: String, param: SpecimenReceptionRequest): SpecimenReceptionResponse {
        adminClient.getEmployeeById(param.collectedBy).run {
            if (this.status == HttpStatus.OK.value()) this.data else throw ValidationException(
                "collectedBy.invalid",
                "collectedBy.invalid"
            )
        }
        val specimen = lisSpecimenService.findBySidAndIsDeletedFalseAndIsActiveTrue(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        specimen.collectedAt = LocalDateTime.now()
        return lisSpecimenService.findSpecimenReception(sid).get()
    }


    fun searchOtherResult(searchModel: OtherTestResultSearch, pageable: Pageable): Page<OtherResultSearchResponse> {
        if (searchModel.serviceGroupCode?.isEmpty() == true)
            searchModel.serviceGroupCode = listOf(
                ServiceGroupCode.XNTBH.code, ServiceGroupCode.XNGPB.code, ServiceGroupCode.XNVS.code,
                ServiceGroupCode.XNVS_KSD.code, ServiceGroupCode.XNVS_NCDD.code,
                ServiceGroupCode.XNVS_STN.code
            )
        return lisServiceResultHeaderService.searchOtherTestResult(searchModel, pageable)
    }

    fun searchTestHistory(
        searchModel: TestResultHistorySearch,
        pageable: Pageable
    ): Page<TestResultHistorySearchResponse> {
        return lisTestResultRepository.searchTestResultHistory(searchModel, pageable)
    }


    //Chuyen phieu chi dinh qua gui ngoai
    fun sendOutTest(registerOrderNumber: String) {
        eventPublisher.publishEvent(RegisterOrderMoveSendOutEvent(registerOrderNumber))
    }

    fun searchCompleteService(
        searchModel: CompleteServiceSearch,
        pageable: Pageable
    ): Page<CompleteServiceSearchResponse> {
        return lisTestResultRepository.searchCompleteService(searchModel, pageable)
    }

    fun searchOutService(searchModel: OutServiceSearch, pageable: Pageable): Page<OutServiceSearchResponse> {
        return lisTestResultRepository.searchOutService(searchModel, pageable)
    }

    fun sendOutService(param: SendOutService): SendOutServiceResponse {
        return SendOutServiceResponse(sentOutAt = LocalDateTime.now())
    }

    fun reportedOutService(param: ReportedOutService): ReportedOutServiceResponse {
        return ReportedOutServiceResponse(
            reportedAt = LocalDateTime.now(),
            "http://localhost:8080/sfsf.png",
            param.note
        )
    }

    fun deliveryOutService(registerOrderNumber: String): DeliveryOutServiceResponse {
        return DeliveryOutServiceResponse(
            signedAt = LocalDateTime.now(),
        )
    }

}