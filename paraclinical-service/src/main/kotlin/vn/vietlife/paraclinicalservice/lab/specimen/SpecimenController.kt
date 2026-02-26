package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.paraclinicalservice.lab.shared.LabTestResultService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/specimen-reception")
class SpecimenController(
    private val labTestResultService: LabTestResultService,
    private val specimenService: SpecimenService
) {
    //Chi tiet tiep nhan mau
    @GetMapping("/{sid}")
    fun getReceptionSpecimenBySid(
        @PathVariable sid: String
    ) = BaseResponse(specimenService.getReceptionSpecimenBySid(sid))

    //Chi tiet tiep nhan mau
    @GetMapping("/{sid}/barcode/{registerServiceId}")
    fun findAllBarcodeBySid(
        @PathVariable sid: String, @PathVariable registerServiceId: UUID, pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(specimenService.findAllBarcodeBySid(sid, registerServiceId, pageable))

    //THem Barcode
    @PostMapping("/{sid}/barcode/{registerServiceId}")
    fun addBarcode(
        @PathVariable sid: String, @PathVariable registerServiceId: UUID
    ) = BaseResponse(specimenService.addBarcode(sid, registerServiceId))

    @GetMapping("/{sid}/prescribed-services")
    fun findAllPrescribedService(
        @PathVariable sid: String, pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(specimenService.findAllPrescribedServiceBySid(sid, pageable))

    @PutMapping("/{sid}/collect")
    fun collectSpecimen(
        @PathVariable sid: String, @RequestBody @Validated param: SpecimenReceptionRequest
    ) = BaseResponse(specimenService.collectSpecimen(sid, param))

    @PutMapping("/{sid}/recollect")
    fun reCollectSpecimen(
        @PathVariable sid: String, @RequestBody @Validated param: SpecimenReceptionRequest
    ) = BaseResponse(specimenService.recollectSpecimen(sid, param))

    @PostMapping("/{sid}/execute")
    fun executeService(
        @PathVariable sid: String, @RequestBody param: ExecutionServiceRequest
    ) = BaseResponse(specimenService.executeService(sid, param))

    @PostMapping("/{sid}/cancel-execute")
    fun cancelExecuteService(
        @PathVariable sid: String, @RequestBody param: ExecutionServiceRequest
    ) = BaseResponse(specimenService.cancelExecuteService(sid, param))
}