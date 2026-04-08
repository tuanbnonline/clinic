package vn.vietlife.paraclinicalservice.lab.shared

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.outpatient.SpecimenStatus
import vn.vietlife.core.constant.outpatient.SpecimenTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.entity.Specimen
import vn.vietlife.paraclinicalservice.lab.entity.SpecimenBarcode
import vn.vietlife.paraclinicalservice.lab.entity.SpecimenTest
import vn.vietlife.paraclinicalservice.lab.event.*
import vn.vietlife.paraclinicalservice.lab.routine.RoutineServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenBarCodeRepository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.LisClient
import vn.vietlife.utils.feign.common.OutpatientClient
import java.time.LocalDateTime

@Service
class LabTestResultService(
    private val objectMapper: ObjectMapper,
    private val serviceResultHeaderService: LabServiceResultHeaderService,
    private val specimenService: SpecimenService,
    private val specimenTestRepository: SpecimenTestRepository,
    private val specimenBarCodeRepository: SpecimenBarCodeRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val adminClient: AdminClient,
    private val lisClient: LisClient,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val i18n: I18n,
    private val outpatientClient: OutpatientClient,
    private val routineServiceTestResultService: RoutineServiceTestResultService,
) {
    @EventListener
    fun onLabServicePrescribedEvent(event: LabServicePrescribedEvent) {
        val prescribedServices = event.prescribedServices
        val specimens = mutableListOf<Specimen>()
        val specimenBarcodes = mutableListOf<SpecimenBarcode>()

        prescribedServices.groupBy { it.registerOrderId }.forEach { (_, group) ->
            val first = group.first()
            val sid = specimenService.getNextSid()
            val specimen = Specimen().apply {
                this.sid = sid
                this@apply.registerOrderId = first.registerOrderId
                patientId = first.patientId
                this.registerId = first.registerId
                status = SpecimenStatus.NEW
                orderAt = LocalDateTime.now()
            }
            specimens.add(specimen)
            group.forEach { ps ->
                specimenBarcodes.add(SpecimenBarcode().apply {
                    registerServiceId = ps.registerServiceId
                    this.sid = sid
                    this.barcode = sid
                })
            }
        }
        specimenBarCodeRepository.saveAll(specimenBarcodes)
        specimenService.saveAll(specimens)
    }

    @EventListener
    fun onLabCancelExecuteServiceEvent(event: LabServiceCancelExecuteEvent) {
        val prescribedServices = event.prescribedServices
        val registerServiceIds = prescribedServices.map { it.registerServiceId!! }
        val serviceResultHeaders = serviceResultHeaderService.getAllByRegisterServiceIdIn(registerServiceIds)
        val serviceResultHeaderIds = serviceResultHeaders.mapNotNull { it.id }

        val specimenTests = specimenTestRepository.findAllByServiceResultHeaderIdIn(serviceResultHeaderIds).onEach {
            it.isActive = false
            it.isDeleted = true
        }

        val routineServiceTestResults = routineServiceTestResultService.getAllByResultHeaderIdIn(serviceResultHeaderIds).onEach {
            it.isActive = false
            it.isDeleted = true
        }

        serviceResultHeaders.forEach {
            it.status = ClsServiceResultHeaderStatus.CANCEL
        }

        routineServiceTestResultService.saveRoutineServiceTestResults(routineServiceTestResults)
        specimenTestRepository.saveAll(specimenTests)

        prescribedServices.forEach {
            outpatientClient.updateRegisterServiceStatus(
                it.registerServiceId!!,
                RegisterServiceStatus.PENDING_EXECUTION
            )
        }

    }

    @EventListener
    fun onLabExecuteServiceEvent(event: LabServiceExecuteEvent) {
        val prescribedServices = event.prescribedServices
        val labAnalyzerId = event.labAnalyzerId
        val practiceMethodId = event.practiceMethod
        val prescribedServiceGroupBy = prescribedServices.groupBy { it.separatePrint!! }
        val serviceResultHeaders = prescribedServiceGroupBy.map { (separatePrint, group) ->
            val resultHeaders = if (separatePrint)
                group.map {
                    modelMapper.map(it, ServiceResultHeader::class.java)
                }
            else {
                //In CHUNG 1 phiếu kết quả -> khi chỉ định đã tạo phiếu phiếu chỉ định theo service_group_id & is_out_service
                group.groupBy { it.registerOrderId!! }.map { (registerOrderId, group) ->
                    val prescribedService = group.first()
                    modelMapper.map(prescribedService, ServiceResultHeader::class.java).apply {
                        registerServiceId = null
                    }
                }
            }
            resultHeaders.forEach { resultHeader ->
                resultHeader.apply {
                    code = serviceResultHeaderService.generateCode(
                        ServiceType.XN.name
                    )
                    practiceMethod = practiceMethodId
                    status = ClsServiceResultHeaderStatus.PROCESSING
                }
            }
            resultHeaders
        }.flatten().let {
            serviceResultHeaderService.saveAllLab(it)
        }

        val registerOrderIds = prescribedServices.map { it.registerOrderId!! }
        val specimenMap =
            specimenService.findAllByRegisterOrderIdIn(registerOrderIds).associateBy { it.registerOrderId!! }
        specimenMap.forEach { (_, specimen) ->
            specimen.labAnalyzerId = labAnalyzerId
        }
        val specimenTests = mutableListOf<SpecimenTest>()
        val refRageMap = if (labAnalyzerId != null) {
            val serviceIds = prescribedServices.map { it.serviceId!! }
            val patient =
                serviceResultHeaderService.findPatientDTOByRegisterOrderId(prescribedServices.first().registerOrderId!!)
            lisClient.getAllRefRangePatientByLabAnalyzerIdAndServiceIds(
                labAnalyzerId, patient.getSex()!!, patient.getAge()!!, serviceIds
            ).run {
                if (status != HttpStatus.OK.value()) throw OperationException(
                    "lisClient.getAllRefRangePatientByLabAnalyzerIdAndServiceIds.failed",
                    "Có lỗi lấy thông tin chỉ tiêu chi tiết."
                )
                data!!
            }.groupBy { it.serviceId!! }
        } else mapOf()

        prescribedServices.forEach { prescribedService ->
            //1 service co the co nhieu chi tieu hoac 1 chi tiet
            val refRanges = refRageMap[prescribedService.serviceId]
            val sid = specimenMap[prescribedService.registerOrderId]!!.sid!!
            val barcodes =
                specimenBarCodeRepository.findAllBySidAndRegisterServiceId(sid, prescribedService.registerServiceId!!)
                    .map {
                        it.barcode!!
                    }.toMutableList()
            if (prescribedService.testParameter == true) {
                //CO CHI TIEU chi tiet THEM NHIEU specimenTest
                refRanges?.forEach { refRange ->
                    val specimenTest = SpecimenTest().apply {
                        this.sid = sid
                        this.barcode = barcodes
                        serviceId = refRange.serviceId
                        parameterId = refRange.parameterId
                        parameterCode = refRange.parameterCode
                        status = SpecimenTestStatus.DRAFT
                        typeData = refRange.typeData
                        unit = refRange.unit
                        referenceRange = refRange.referenceRange
                        this.labAnalyzerId = labAnalyzerId
                    }
                    specimenTests.add(specimenTest)
                }
            } else {
                //KO CHI TIEU chi tiet THEM 1 specimenTest
                val refRange = refRanges?.firstOrNull()
                val specimenTest = SpecimenTest().apply {
                    this.sid = sid
                    this.barcode = barcodes
                    serviceId = prescribedService.serviceId
                    parameterId = refRange?.parameterId
                    parameterCode = refRange?.parameterCode
                    status = SpecimenTestStatus.DRAFT
                    typeData = refRange?.typeData
                    unit = refRange?.unit
                    referenceRange = refRange?.referenceRange
                    this.labAnalyzerId = labAnalyzerId
                }
                specimenTests.add(specimenTest)
            }
        }

        specimenTestRepository.saveAll(specimenTests)

        val prescribedServicesMap = prescribedServices.associate { it.serviceId!! to (it.isLis == true) }
        specimenTests.filter { prescribedServicesMap[it.serviceId] == true }
            .map { it.id!! }
            .takeIf { it.isNotEmpty() }?.let {
                eventPublisher.publishEvent(Lab2LisEvent(it))
            }

        val serviceResultHeaderMap =
            serviceResultHeaders.associate { (it.registerServiceId ?: it.registerOrderId!!) to it.id!! }

        prescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNHH.code || it.serviceGroupCode == ServiceGroupCode.XNNT.code || it.serviceGroupCode == ServiceGroupCode.XNSH.code || it.serviceGroupCode == ServiceGroupCode.XNMD.code || it.serviceGroupCode == ServiceGroupCode.XNDN.code
        }.map {
            val resultHeaderId =
                serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
            RoutineExecuteService(
                resultHeaderId, it.serviceId!!, specimenMap[it.registerOrderId]!!.sid!!, it.separatePrint!!
            )
        }.takeIf { it.isNotEmpty() }?.let {
            eventPublisher.publishEvent(RoutineServiceExecuteEvent(it))
        }

        //cytology //TBH
        prescribedServices.filter { it.serviceGroupCode == ServiceGroupCode.XNTBH.code }.map {
            val resultHeaderId =
                serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
            LabExecuteService(resultHeaderId, it.serviceId!!)
        }.takeIf { it.isNotEmpty() }?.let {
            eventPublisher.publishEvent(CytologyServiceExecuteEvent(it))
        }

        //Pathology GPB
        prescribedServices.filter { it.serviceGroupCode == ServiceGroupCode.XNGPB.code }.map {
            val resultHeaderId =
                serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
            LabExecuteService(resultHeaderId, it.serviceId!!)
        }.takeIf { it.isNotEmpty() }?.let {
            eventPublisher.publishEvent(PathologyServiceExecuteEvent(it))
        }

        //Microbiology VS
        prescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNVS.code
        }.map {
            val resultHeaderId =
                serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
            LabExecuteService(resultHeaderId, it.serviceId!!)
        }.takeIf { it.isNotEmpty() }?.also {
            eventPublisher.publishEvent(MicrobiologyServiceExecuteEvent(it))
        }

        //DOUBLE XNDT
        prescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNDT.code
        }.map {
            val resultHeaderId =
                serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
            LabExecuteService(resultHeaderId, it.serviceId!!)
        }.takeIf { it.isNotEmpty() }?.also {
            eventPublisher.publishEvent(DoublePrescribedServiceEvent(it))
        }

        //TRIPLE XNTT
        prescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNTT.code
        }.map {
            val resultHeaderId =
                serviceResultHeaderMap[it.registerServiceId] ?: serviceResultHeaderMap[it.registerOrderId]!!
            LabExecuteService(resultHeaderId, it.serviceId!!)
        }.takeIf { it.isNotEmpty() }?.also {
            eventPublisher.publishEvent(TripleServiceExecuteEvent(it))
        }

        prescribedServices.mapNotNull { it.registerServiceId }
            .takeIf {
                it.isNotEmpty()
            }?.forEach { registerServiceId ->
                outpatientClient.updateRegisterServiceStatus(registerServiceId, RegisterServiceStatus.EXECUTING)
            }
    }

    @EventListener
    fun onLabDeletedPrescribedServiceEvent(event: LabServiceDeletedEvent) {
        val deletedPrescribedServices = event.deletedPrescribedServices
        //XNTT,XNHH, XNSH
        deletedPrescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNHH.code || it.serviceGroupCode == ServiceGroupCode.XNNT.code || it.serviceGroupCode == ServiceGroupCode.XNSH.code || it.serviceGroupCode == ServiceGroupCode.XNMD.code || it.serviceGroupCode == ServiceGroupCode.XNDN.code
        }.takeIf { it.isNotEmpty() }?.let {
            eventPublisher.publishEvent(RoutineServiceDeletedEvent(deletedPrescribedServices))
        }

        //cytology //TBH
        deletedPrescribedServices.filter { it.serviceGroupCode == ServiceGroupCode.XNTBH.code }
            .takeIf { it.isNotEmpty() }?.let {
                eventPublisher.publishEvent(CytologyServiceDeletedEvent(it))
            }

        //Pathology GPB
        deletedPrescribedServices.filter { it.serviceGroupCode == ServiceGroupCode.XNGPB.code }
            .takeIf { it.isNotEmpty() }?.let {
                eventPublisher.publishEvent(PathologyServiceDeletedEvent(it))
            }

        //Microbiology VS
        deletedPrescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNVS.code
        }.takeIf { it.isNotEmpty() }?.also {
            eventPublisher.publishEvent(MicrobiologyServiceDeletedEvent(it))
        }

        //DOUBLE XNDT
        deletedPrescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNDT.code
        }.takeIf { it.isNotEmpty() }?.also {
            eventPublisher.publishEvent(DoubleServiceDeletedEvent(it))
        }

        //TRIPLE XNTT
        deletedPrescribedServices.filter {
            it.serviceGroupCode == ServiceGroupCode.XNTT.code
        }.takeIf { it.isNotEmpty() }?.also {
            eventPublisher.publishEvent(TripleServiceDeletedEvent(it))
        }
    }
}