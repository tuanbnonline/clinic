package vn.vietlife.outpatientservice.business.lis.screen.specimen_receiption

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.business.lis.screen.LisTestResultService
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/specimen-reception")
class SpecimenReceptionController(
    private val lisTestResultService: LisTestResultService,
    private val specimenReceptionService: SpecimenReceptionService
) {
    //Chi tiet tiep nhan mau
    @GetMapping("/{sid}")
    fun findBySid(
        @PathVariable sid: String
    ): BaseResponse {
        return BaseResponse(specimenReceptionService.findBySid(sid))
    }

    //Chi tiet tiep nhan mau
    @GetMapping("/{sid}/barcode")
    fun findAllBarcodeBySid(
        @PathVariable sid: String, pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(specimenReceptionService.findAllBarcodeBySid(sid, pageable))
    }

    //THem Barcode
    @PostMapping("/{sid}/barcode/{serviceId}")
    fun addBarcode(
        @PathVariable sid: String, @PathVariable serviceId: UUID
    ): BaseResponse {
        return BaseResponse(specimenReceptionService.addBarcode(sid, serviceId))
    }

    @GetMapping("/{sid}/prescribed-services")
    fun findAllPrescribedService(
        @PathVariable sid: String, pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(specimenReceptionService.findAllPrescribedServiceBySid(sid, pageable))
    }

    @PutMapping("/{sid}")
    fun collectSpecimen(
        @PathVariable sid: String, @RequestBody param: SpecimenReceptionRequest
    ): BaseResponse {
        return BaseResponse(specimenReceptionService.collectSpecimen(sid, param))
    }
}