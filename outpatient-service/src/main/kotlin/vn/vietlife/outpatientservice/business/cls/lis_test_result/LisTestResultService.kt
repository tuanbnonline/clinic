package vn.vietlife.outpatientservice.business.cls.lis_test_result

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
import vn.vietlife.outpatientservice.business.cls.ServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.SpecimenService
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenTestRepository
import vn.vietlife.outpatientservice.business.cls.entity.*
import vn.vietlife.outpatientservice.business.event.*
import vn.vietlife.outpatientservice.business.register.exception.RegisterServiceOperationException
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDateTime

@Service
class LisTestResultService(
    private val serviceResultHeaderService: ServiceResultHeaderService,
    private val specimenService: SpecimenService,
    private val clsSpecimenTestRepository: ClsSpecimenTestRepository,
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

        serviceResultHeaderService.saveAll(serviceResultHeaders)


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
            val sid = specimenService.getNextSid()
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

        specimenService.saveAll(specimens)
        clsSpecimenTestRepository.saveAll(specimenTests)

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


    fun findAllPrescribedServiceReception(
        registerCode: String, pageable: Pageable
    ): Page<PrescribedServiceReceptionResponse> {
        return registerServiceRepository.findAllPrescribedServiceReception(registerCode, pageable)
    }

    @Transactional
    fun collectSpecimen(sid: String, param: SpecimenReceptionRequest): SpecimenReceptionResponse {
        adminClient.getEmployeeById(param.collectedBy).run {
            if (this.status == HttpStatus.OK.value()) this.data else throw ValidationException(
                "collectedBy.invalid",
                "collectedBy.invalid"
            )
        }
        val specimen = specimenService.findBySidAndIsDeletedFalseAndIsActiveTrue(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        specimen.collectedAt = LocalDateTime.now()
        return specimenService.findSpecimenReception(sid).get()
    }


    fun searchOtherResult(searchModel: OtherTestResultSearch, pageable: Pageable): Page<OtherResultSearchResponse> {
        if (searchModel.serviceGroupCode?.isEmpty() == true)
            searchModel.serviceGroupCode = listOf("XNTBH", "XNGPB", "XNVS")
        return serviceResultHeaderService.searchOtherTestResult(searchModel, pageable)
    }


}