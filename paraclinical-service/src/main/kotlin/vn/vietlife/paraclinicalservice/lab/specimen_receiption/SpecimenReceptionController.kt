package vn.vietlife.paraclinicalservice.lab.specimen_receiption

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
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/specimen-reception")
class SpecimenReceptionController(
    private val labTestResultService: LabTestResultService,
    private val specimenReceptionService: SpecimenReceptionService
) {
    //Chi tiet tiep nhan mau
    @GetMapping("/{sid}")
    fun findBySid(
        @PathVariable sid: String
    ) = BaseResponse(specimenReceptionService.findBySid(sid))

    //Chi tiet tiep nhan mau
    @GetMapping("/{sid}/barcode/{serviceId}")
    fun findAllBarcodeBySid(
        @PathVariable sid: String, @PathVariable serviceId: UUID, pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(specimenReceptionService.findAllBarcodeBySid(sid, serviceId, pageable))

    //THem Barcode
    @PostMapping("/{sid}/barcode/{serviceId}")
    fun addBarcode(
        @PathVariable sid: String, @PathVariable serviceId: UUID
    ) = BaseResponse(specimenReceptionService.addBarcode(sid, serviceId))

    @GetMapping("/{sid}/prescribed-services")
    fun findAllPrescribedService(
        @PathVariable sid: String, pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(specimenReceptionService.findAllPrescribedServiceBySid(sid, pageable))

    @PutMapping("/{sid}/collect")
    fun collectSpecimen(
        @PathVariable sid: String, @RequestBody @Validated param: SpecimenReceptionRequest
    ) = BaseResponse(specimenReceptionService.collectSpecimen(sid, param))

    @PutMapping("/{sid}/recollect")
    fun reCollectSpecimen(
        @PathVariable sid: String, @RequestBody @Validated param: SpecimenReceptionRequest
    ) = BaseResponse(specimenReceptionService.recollectSpecimen(sid, param))
}