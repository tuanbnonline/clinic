package vn.vietlife.paraclinicalservice.lab.screen

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.SpecimenStatus
import vn.vietlife.core.constant.outpatient.SpecimenTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.entity.Specimen
import vn.vietlife.paraclinicalservice.lab.entity.SpecimenTest
import vn.vietlife.paraclinicalservice.lab.event.CytologyPrescribedService
import vn.vietlife.paraclinicalservice.lab.event.CytologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.DoublePrescribedService
import vn.vietlife.paraclinicalservice.lab.event.DoublePrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.LabPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.MicrobiologyPrescribedService
import vn.vietlife.paraclinicalservice.lab.event.MicrobiologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.PathologyPrescribedService
import vn.vietlife.paraclinicalservice.lab.event.PathologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.RoutinePrescribedService
import vn.vietlife.paraclinicalservice.lab.event.RoutinePrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.TriplePrescribedService
import vn.vietlife.paraclinicalservice.lab.event.TriplePrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.screen.dto.CompleteServiceSearch
import vn.vietlife.paraclinicalservice.lab.screen.dto.CompleteServiceSearchResponse
import vn.vietlife.paraclinicalservice.lab.screen.dto.OtherResultSearchResponse
import vn.vietlife.paraclinicalservice.lab.screen.dto.OtherTestResultLabSearch
import vn.vietlife.paraclinicalservice.lab.screen.dto.TestResultHistorySearch
import vn.vietlife.paraclinicalservice.lab.screen.dto.TestResultHistorySearchResponse
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.LisClient
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignRequest
import vn.vietlife.utils.feign.dto.ServiceParameterFeignRequest
import java.time.LocalDateTime

@Service
class LabTestResultService(
    private val objectMapper: ObjectMapper,
    private val labTestResultRepository: LabTestResultRepository,
    private val serviceResultHeaderService: LabServiceResultHeaderService,
    private val specimenService: SpecimenService,
    private val specimenTestRepository: SpecimenTestRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val adminClient: AdminClient,
    private val lisClient: LisClient,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val i18n: I18n
) {
    @EventListener
    fun onLisServicePrescribedEvent(event: LabPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices

        //In KQ riêng:
        // IF separatePrint = true -> 1 PrescribedService -> 1 phiếu 1 phiếu kết quả
        // IF separatePrint = false {
        //      IF Cùng nhóm && Cùng Phiếu chỉ định {
        //          In CHUNG 1 phiếu kết quả
        //      }ELSE
        //          In RIÊNG  1 phiếu kết quả
        // }

        val prescribedServiceGroupBy = prescribedServices.groupBy { it.separatePrint!! }
        val serviceResultHeaders = prescribedServiceGroupBy.map { (separatePrint, group) ->

            if (separatePrint)
                group.map {
                    modelMapper.map(it, ServiceResultHeader::class.java)
                        .apply {
                            code = serviceResultHeaderService.generateCode(
                                it.serviceTypeCode!!
                            )
                            status = ClsServiceResultHeaderStatus.DRAFT
                        }
                }
            else {
                //In CHUNG 1 phiếu kết quả -> khi chỉ định đã tạo phiếu phiếu chỉ định theo service_group_id & is_out_service
                group.groupBy { it.registerOrderId!! }.map { (registerOrderId, group) ->
                    val prescribedService = group.first()
                    modelMapper.map(prescribedService, ServiceResultHeader::class.java).apply {
                        registerServiceId = null
                        code = serviceResultHeaderService.generateCode(
                            prescribedService.serviceTypeCode!!
                        )
                        status = ClsServiceResultHeaderStatus.DRAFT
                    }
//                    ServiceResultHeader().apply {
//                        code = serviceResultHeaderService.generateCode(
//                            prescribedService.serviceTypeCode!!
//                        )
//                        this@apply.registerOrderId = registerOrderId
//                        serviceGroupId = prescribedService.serviceGroupId
//                        registerOrderNumber = prescribedService.registerOrderNumber
//                        deptService = prescribedService.deptService
//                        isSentOut = prescribedService.isSentOut
//                        status = ClsServiceResultHeaderStatus.DRAFT
//                    }
                }
            }
        }.flatMap {
            it
        }.let {
            serviceResultHeaderService.saveAllLab(it)
        }

        val serviceIds = prescribedServices.map { it.serviceId!! }
        val serviceParameters = adminClient.getAllServiceParameterByServiceIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data.content else throw OperationException(
                code = "notFound",
                message = i18n.getMessage("registerService.notFound")
            )
        }

        val serviceParameterMap = serviceParameters.groupBy { it.serviceId }

        val specimens = mutableListOf<Specimen>()
        val specimenTests = mutableListOf<SpecimenTest>()

        prescribedServices.groupBy { it.registerOrderId }.forEach { (registerOrderId, group) ->
            val first = group.first()
            val sid = specimenService.getNextSid()
            val specimen = Specimen().apply {
                this.sid = sid
                barcode?.add(sid)
                this@apply.registerOrderId = registerOrderId
                patientId = first.patientId
                this.registerId = first.registerId
                status = SpecimenStatus.NEW
                orderAt = LocalDateTime.now()
            }

            specimens.add(specimen)

            //1 service co the co nhieu chi tieu hoac 1 chi tiet
            group.forEach { prescribedService ->
                val sParameterByServiceId = serviceParameterMap[prescribedService.serviceId]
                if (prescribedService.testParameter!!) {
                    //CO CHI TIEU chi tiet THEM NHIEU specimenTest
                    sParameterByServiceId?.forEach { sParameter ->
                        val specimenTest = SpecimenTest().apply {
                            this.sid = sid
                            barcode = sid
                            serviceId = sParameter.serviceId
                            parameterId = sParameter.id
                            parameterCode = sParameter.parameterCode
                            status = SpecimenTestStatus.DRAFT
                        }
                        specimenTests.add(specimenTest)
                    }
                } else {
                    //KO CHI TIEU chi tiet THEM 1 specimenTest
                    val sParameter = sParameterByServiceId?.first()
                    val specimenTest = SpecimenTest().apply {
                        this.sid = sid
                        barcode = sid
                        serviceId = sParameter?.serviceId
                        parameterId = sParameter?.id
                        parameterCode = sParameter?.parameterCode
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
            serviceResultHeaderService.findPatientDTOByRegisterOrderId(prescribedServices.first().registerOrderId!!)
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
                typeData = serviceRefRangeMap[key]?.typeData
                unit = serviceRefRangeMap[key]?.unit
                referenceRange = serviceRefRangeMap[key]?.referenceRange
            }
        }


        specimenService.saveAll(specimens)
        specimenTestRepository.saveAll(specimenTests)

        // registerServiceId & registerOrderId la UUID nen se ko bi trung key
        //Neu registerServiceId=null mỗi registerOrderId chi co 1 serviceResultHeader
        val serviceResultHeaderMap =
            serviceResultHeaders.associate { (it.registerServiceId ?: it.registerOrderId!!) to it.id!! }

        val specimenMap = specimens.associate { it.registerOrderId!! to it.sid }

        //XNTT,XNHH, XNSH
        prescribedServices
            .filter {
                it.serviceGroupCode == ServiceGroupCode.XNHH.code
                        || it.serviceGroupCode == ServiceGroupCode.XNNT.code
                        || it.serviceGroupCode == ServiceGroupCode.XNSH.code
            }
            .map {
                val resultHeaderId =
                    serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
                RoutinePrescribedService(
                    resultHeaderId,
                    specimenMap[it.registerOrderId]!!,
                    it.serviceId!!,
                    it.separatePrint!!
                )
            }
            .takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(RoutinePrescribedServiceEvent(it))
            }

        //cytology //TBH
        prescribedServices
            .filter { it.serviceGroupCode == ServiceGroupCode.XNTBH.code }
            .map {
                val resultHeaderId =
                    serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
                CytologyPrescribedService(resultHeaderId, it.serviceId!!)
            }
            .takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(CytologyPrescribedServiceEvent(it))
            }


        //Pathology GPB
        prescribedServices
            .filter { it.serviceGroupCode == ServiceGroupCode.XNGPB.code }
            .map {
                val resultHeaderId =
                    serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
                PathologyPrescribedService(resultHeaderId, it.serviceId!!)
            }
            .takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(PathologyPrescribedServiceEvent(it))
            }

        //Microbiology VS
        prescribedServices
            .filter {
                it.serviceGroupCode == ServiceGroupCode.XNVS.code
            }
            .map {
                val resultHeaderId =
                    serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
                MicrobiologyPrescribedService(resultHeaderId, it.serviceId!!)
            }
            .takeIf { it.isNotEmpty() }
            ?.also {
                eventPublisher.publishEvent(MicrobiologyPrescribedServiceEvent(it))
            }

        //DOUBLE XNDT
        prescribedServices
            .filter {
                it.serviceGroupCode == ServiceGroupCode.XNDT.code
            }.map {
                val resultHeaderId =
                    serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
                DoublePrescribedService(resultHeaderId, it.serviceId!!)
            }
            .takeIf { it.isNotEmpty() }
            ?.also {
                eventPublisher.publishEvent(DoublePrescribedServiceEvent(it))
            }

        //TRIPLE XNTT
        prescribedServices
            .filter {
                it.serviceGroupCode == ServiceGroupCode.XNTT.code
            }.map {
                val resultHeaderId =
                    serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
                TriplePrescribedService(resultHeaderId, it.serviceId!!)
            }
            .takeIf { it.isNotEmpty() }
            ?.also {
                eventPublisher.publishEvent(TriplePrescribedServiceEvent(it))
            }
    }

    fun searchOtherResult(searchModel: OtherTestResultLabSearch, pageable: Pageable): Page<OtherResultSearchResponse> {
        if (searchModel.serviceGroupCodes!!.isEmpty())
            searchModel.serviceGroupCodes!!.addAll(
                listOf(
                    ServiceGroupCode.XNDT.code,
                    ServiceGroupCode.XNTT.code,
                    ServiceGroupCode.XNVS.code,
                    ServiceGroupCode.XNTBH.code,
                    ServiceGroupCode.XNGPB.code
                )
            )
        return labTestResultRepository.searchOtherServiceResult(
            searchModel,
            false,
            pageable
        )
    }

    fun searchTestHistory(
        searchModel: TestResultHistorySearch,
        pageable: Pageable
    ): Page<TestResultHistorySearchResponse> {
        return labTestResultRepository.searchTestResultHistory(searchModel, pageable)
    }


    fun searchCompleteService(
        searchModel: CompleteServiceSearch,
        pageable: Pageable
    ): Page<CompleteServiceSearchResponse> {
        return labTestResultRepository.searchCompleteService(
            searchModel,
            ClsServiceResultHeaderStatus.COMPLETE.name,
            ServiceType.XN.code,
            pageable
        )
    }


}