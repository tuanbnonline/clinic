package vn.vietlife.paraclinicalservice.lab.microbiology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.core.constant.paraclinical.DoiTuongXNSoiTrucTiep
import vn.vietlife.core.constant.paraclinical.DoiTuongXNViSinhVat
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.PathologyServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.*
import vn.vietlife.paraclinicalservice.lab.event.MicrobiologyPrescribedServiceDeletedEvent
import vn.vietlife.paraclinicalservice.lab.event.MicrobiologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.pathology.PathologyServiceTestResultRequest
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.shared.ResultCancelReasonRepository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.OutpatientClient
import java.util.*

@Service
class MicrobiologyServiceTestService(
    val microscopyStainServiceTestResultRepository: MicroscopyStainServiceTestResultRepository,
    val microbiologyTestMethodRepository: MicrobiologyTestMethodRepository,
    val microBiochemicalServiceTestResultRepository: MicroBiochemicalServiceTestResultRepository,
    val microBiochemicalServiceTestResultDetailRepository: MicroBiochemicalServiceTestResultDetailRepository,
    val microObservationServiceTestResultRepository: MicroObservationServiceTestResultRepository,
    val antibiogramServiceTestResultRepository: AntibiogramServiceTestResultRepository,
    resultCancelReasonRepository: ResultCancelReasonRepository,
    eventPublisher: ApplicationEventPublisher,
    specimenService: SpecimenService,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    modelMapper: ModelMapper,
    requestUtils: RequestUtils,
    attachmentService: AttachmentService,
    outpatientClient: OutpatientClient
) : AbstractServiceTestResultService(
    eventPublisher,
    labServiceResultHeaderService,
    specimenService,
    modelMapper,
    attachmentService,
    outpatientClient,
    requestUtils,
    resultCancelReasonRepository
) {
    @EventListener
    fun onMicrobiologyPrescribedServiceEvent(event: MicrobiologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        prescribedServices.forEach {
            val resultHeaderId = it.resultHeaderId
            val microscopyStain =
                modelMapper.map(it, MicroscopyStainServiceTestResult::class.java).apply {
                    this.resultHeaderId = resultHeaderId
                    status = ServiceResultTestStatus.DRAFT
                }
            microscopyStainServiceTestResultRepository.save(microscopyStain)

            microbiologyTestMethodRepository.saveAll(
                listOf(
                    MicrobiologyTestMethod().apply {
                        microStainId = microscopyStain.id
                        objectId = DoiTuongXNSoiTrucTiep.VI_KHUAN_AI_KHI
                    },
                    MicrobiologyTestMethod().apply {
                        microStainId = microscopyStain.id
                        objectId = DoiTuongXNSoiTrucTiep.VI_KHUAN_KI_KHI
                    },
                    MicrobiologyTestMethod().apply {
                        microStainId = microscopyStain.id
                        objectId = DoiTuongXNSoiTrucTiep.NAM
                    })
            )

            val microBiochemical =
                modelMapper.map(it, MicroBiochemicalServiceTestResult::class.java).apply {
                    this.resultHeaderId = resultHeaderId
                    status = ServiceResultTestStatus.DRAFT
                }
            microBiochemicalServiceTestResultRepository.save(microBiochemical)

            microBiochemicalServiceTestResultDetailRepository.saveAll(
                listOf(
                    MicroBiochemicalServiceTestResultDetail().apply {
                        microBiochemicalId = microBiochemical.id
                        objectId = DoiTuongXNViSinhVat._1
                    },
                    MicroBiochemicalServiceTestResultDetail().apply {
                        microBiochemicalId = microBiochemical.id
                        objectId = DoiTuongXNViSinhVat._2
                    }
                )
            )


//            val cultivation = modelMapper.map(it, CultivationServiceTestResult::class.java).apply {
//                this.resultHeaderId = resultHeaderId
//                status = ServiceResultTestStatus.DRAFT
//            }
//            cultivationServiceTestResultRepository.save(cultivation)
//
//            val antibiogram = modelMapper.map(it, AntibiogramServiceTestResult::class.java).apply {
//                this.resultHeaderId = resultHeaderId
//                status = ServiceResultTestStatus.DRAFT
//            }
//            antibiogramServiceTestResultRepository.save(antibiogram)
        }
    }

    @EventListener
    fun onMicrobiologyPrescribedServiceDeletedEvent(event: MicrobiologyPrescribedServiceDeletedEvent) {
        val resultHeaderIds = event.prescribedServices.map { it.resultHeaderId!! }
        microscopyStainServiceTestResultRepository.findAllByResultHeaderIdIn(resultHeaderIds).map { it.id!! }
            .takeIf { it.isNotEmpty() }
            ?.let {
                microbiologyTestMethodRepository.softDeleteAllByMicroscopyStainIdIn(it)
                microscopyStainServiceTestResultRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
            }


        microBiochemicalServiceTestResultRepository.findAllByResultHeaderIdIn(resultHeaderIds).map { it.id!! }
            .takeIf { it.isNotEmpty() }
            ?.let {
                microBiochemicalServiceTestResultDetailRepository.softDeleteAllByMicroBiochemicalIdIn(it)
                microBiochemicalServiceTestResultRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
            }

        microObservationServiceTestResultRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
        antibiogramServiceTestResultRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)

        labServiceResultHeaderService.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
    }

    fun getMicroscopyStainByResultHeaderId(resultHeaderId: UUID): MicroscopyStainServiceTestResult {
        return microscopyStainServiceTestResultRepository.findByResultHeaderId(resultHeaderId).orElseThrow {
            NotFoundException("microscopyStain.notFound", "Không tìm thấy kết quả soi tươi.")
        }
    }

    fun getMicroBiochemicalStainByResultHeaderId(resultHeaderId: UUID): MicroBiochemicalServiceTestResult {
        return microBiochemicalServiceTestResultRepository.findByResultHeaderId(resultHeaderId).orElseThrow {
            NotFoundException("microBiochemical.notFound", "Không tìm thấy các tính chất vi sinh vật.")
        }
    }

    fun getAllMicroObservationByResultHeaderId(resultHeaderId: UUID): List<MicroObservationServiceTestResult> {
        return microObservationServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
    }

    fun getAntibiogramByResultHeaderId(resultHeaderId: UUID): List<AntibiogramServiceTestResult> {
        return antibiogramServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
    }


    fun findDetailByResultHeaderIdAndServiceId(
        resultHeaderId: UUID, serviceId: UUID
    ): MicrobiologyServiceTestResultResponse {
        val resultHeaderDTO = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeaderDTO, MicrobiologyServiceTestResultResponse::class.java)
        val microscopyStain = getMicroscopyStainByResultHeaderId(resultHeaderId)
        dto.microscopyStain = modelMapper.map(microscopyStain, MicroscopyStain::class.java)
        dto.microscopyStain!!.microTestMethods =
            microbiologyTestMethodRepository.findAllByMicroStainId(microscopyStain.id!!).map {
                modelMapper.map(it, MicroTestMethod::class.java).apply {
                    objectName = it.objectId?.label
                }
            }

        val microBiochemical = getMicroBiochemicalStainByResultHeaderId(resultHeaderId)
        dto.microBiochemical = modelMapper.map(microBiochemical, MicroBiochemical::class.java)
        dto.microBiochemical!!.details =
            microBiochemicalServiceTestResultDetailRepository.findAllByMicroBiochemicalId(microBiochemical.id!!).map {
                modelMapper.map(it, MicroBiochemicalDetail::class.java).apply {
                    objectName = it.objectId?.label
                }
            }

        dto.microObservations = getAllMicroObservationByResultHeaderId(resultHeaderId).map {
            modelMapper.map(
                it,
                MicroObservation::class.java
            )
        }
        dto.antibiograms =
            getAntibiogramByResultHeaderId(resultHeaderId).map { modelMapper.map(it, Antibiogram::class.java) }
        return dto
    }


    @Transactional
    fun save(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: MicrobiologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?,
        microObservationImageAttachFile: List<MultipartFile>? //ảnh soi tuoi
    ): ServiceResultHeader {

        val microscopyStain =
            getMicroscopyStainByResultHeaderId(resultHeaderId)
        modelMapper.map(param.microscopyStain, microscopyStain)

        val microTestMethodMap = param.microscopyStain?.microTestMethods?.associate { it.id to it }

        microbiologyTestMethodRepository.findAllById(microTestMethodMap?.keys!!).forEach {
            modelMapper.map(microTestMethodMap[it.id], it)
        }


        val microBiochemical =
            getMicroBiochemicalStainByResultHeaderId(resultHeaderId)
        modelMapper.map(param.microBiochemical, microBiochemical)
        val microBiochemicalDetailsMap = param.microBiochemical?.details?.associate { it.id to it }
        microBiochemicalServiceTestResultDetailRepository.findAllById(microBiochemicalDetailsMap?.keys!!).forEach {
            modelMapper.map(microBiochemicalDetailsMap[it.id], it)
        }


        param.microObservations?.map {
            modelMapper.map(it, MicroObservationServiceTestResult::class.java).apply {
                this@apply.resultHeaderId = resultHeaderId
                this@apply.serviceId = serviceId
            }
        }.takeIf {
            it?.isNotEmpty() ?: false
        }?.let {
            microObservationServiceTestResultRepository.saveAll(it)
        }

        param.antibiograms?.map {
            modelMapper.map(it, AntibiogramServiceTestResult::class.java).apply {
                this@apply.resultHeaderId = resultHeaderId
                this@apply.serviceId = serviceId
            }
        }.takeIf {
            it?.isNotEmpty() ?: false
        }?.let {
            antibiogramServiceTestResultRepository.saveAll(it)
        }

//        //1. Dòng này nằm đầu tên
        val serviceResultHeader = saveResultHeader(resultHeaderId, param, resultHeaderAttachFile)
//        //2. Khong dao nguoc thu tu
//        val resultTemplateAttachmentIds = param.microscopyStain?.resultTemplateAttachmentIds
//        if (resultTemplateAttachmentIds != null && resultTemplateAttachmentIds.isNotEmpty())
//            attachmentService.copyMultiAttachment(
//                resultTemplateAttachmentIds,
//                resultHeaderId,
//                ObjectType.SERVICE_RESULT_HEADER
//            )
        return serviceResultHeader
    }

    @Transactional
    fun saveTemporarily(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: MicrobiologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?,
        microObservationImageAttachFile: List<MultipartFile>?
    ) {
        val serviceResultHeader =
            save(resultHeaderId, serviceId, param, resultHeaderAttachFile, microObservationImageAttachFile)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PROCESSING
    }

    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
//        val microObservation = microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
//            resultHeaderId, serviceId
//        ).orElseThrow {
//            SERVICE_TEST_RESULT_NOT_FOUND
//        }
//        microObservation.status = ServiceResultTestStatus.CONFIRM

    }

    override fun cancelConfirmationServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {

//        val antibiogram = antibiogramServiceTestResultRepository.findByResultHeaderIdAndServiceId(
//            resultHeaderId, serviceId
//        ).orElseThrow {
//            SERVICE_TEST_RESULT_NOT_FOUND
//        }
//        antibiogram.status = ServiceResultTestStatus.DRAFT
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return true;
//        return listOf(
//            microObservationServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId),
//            cultivationServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId),
//            antibiogramServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
//        ).all { results ->
//            results.all { it.status == ServiceResultTestStatus.CONFIRM }
//        }
    }

    override fun getServiceTestResultByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): AbstractServiceTestResult {
        throw OperationException("method.notSupport", "Không hổ trợ")
    }

    @Transactional
    fun rereleaseResult(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: MicrobiologyServiceTestResultRequest,
        attachFiles: List<MultipartFile>?
    ): UUID {
        val serviceResultHeader = super.rereleaseResult(resultHeaderId, param, attachFiles)
        val newResultHeaderId = serviceResultHeader.id
        val microscopyStain =
            modelMapper.map(param.microscopyStain, MicroscopyStainServiceTestResult::class.java).apply {
                id = null
                this@apply.resultHeaderId = newResultHeaderId
                this@apply.serviceId = serviceId
                status = ServiceResultTestStatus.CONFIRM
            }
        microscopyStainServiceTestResultRepository.save(microscopyStain)

        param.microscopyStain?.microTestMethods?.map {
            modelMapper.map(it, MicrobiologyTestMethod::class.java).apply {
                id = null
                microStainId = microscopyStain.id
                objectId = DoiTuongXNSoiTrucTiep.parse(it.objectName!!)
            }
        }?.takeIf {
            it.isNotEmpty()
        }?.let {
            microbiologyTestMethodRepository.saveAll(it)
        }


        val microBiochemical =
            modelMapper.map(param.microBiochemical, MicroBiochemicalServiceTestResult::class.java).apply {
                id = null
                this@apply.resultHeaderId = newResultHeaderId
                this@apply.serviceId = serviceId
                status = ServiceResultTestStatus.CONFIRM
            }
        microBiochemicalServiceTestResultRepository.save(microBiochemical)

        param.microBiochemical?.details?.map {
            modelMapper.map(it, MicroBiochemicalServiceTestResultDetail::class.java).apply {
                id = null
                microBiochemicalId = microBiochemical.id
                objectId = DoiTuongXNViSinhVat.parse(it.objectName!!)
            }
        }?.takeIf {
            it.isNotEmpty()
        }?.let {
            microBiochemicalServiceTestResultDetailRepository.saveAll(it)
        }


        param.microObservations?.map {
            modelMapper.map(it, MicroObservationServiceTestResult::class.java).apply {
                id = null
                this@apply.resultHeaderId = newResultHeaderId
                this@apply.serviceId = serviceId
            }
        }.takeIf {
            it?.isNotEmpty() ?: false
        }?.let {
            microObservationServiceTestResultRepository.saveAll(it)
        }

        param.antibiograms?.map {
            modelMapper.map(it, AntibiogramServiceTestResult::class.java).apply {
                id = null
                this@apply.resultHeaderId = newResultHeaderId
                this@apply.serviceId = serviceId
            }
        }.takeIf {
            it?.isNotEmpty() ?: false
        }?.let {
            antibiogramServiceTestResultRepository.saveAll(it)
        }
        return serviceResultHeader.id!!
    }
}