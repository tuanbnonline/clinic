package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail
import vn.vietlife.pharmaservice.business.pharma.service.PharmaTemplateService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/pharma-templates")
class PharmaTemplateController(
    private val pharmaTemplateService: PharmaTemplateService
) {
    @GetMapping("outpatient-prescriptions")
    fun searchOutpatientPrescriptionTemplate(
        pharmaTemplateName: String,
        ownerId: Long?,
        pageable: Pageable
    ) = BaseResponse(pharmaTemplateService.searchOutpatientPrescriptionTemplate(pharmaTemplateName, ownerId, pageable))

    @PostMapping("")
    fun savePharmaTemplate(@RequestBody pharmaTemplate: PharmaTemplate) =
        BaseResponse(pharmaTemplateService.savePharmaTemplate(pharmaTemplate))

    @GetMapping("/{pharmaTemplateId}")
    fun getPharmaTemplate(@PathVariable pharmaTemplateId: Long) =
        BaseResponse(pharmaTemplateService.getPharmaTemplate(pharmaTemplateId))

    @GetMapping("{pharmaTemplateId}/details")
    fun getPharmaTemplateDetails(
        @PathVariable pharmaTemplateId: Long,
        pageable: Pageable
    ) = BaseResponse(pharmaTemplateService.getPharmaTemplateDetails(pharmaTemplateId, pageable))

    @PostMapping("{pharmaTemplateId}/details")
    fun savePharmaTemplateDetails(
        @PathVariable pharmaTemplateId: Long,
        @RequestBody pharmaTemplateDetails: List<PharmaTemplateDetail>
    ) = BaseResponse(pharmaTemplateService.savePharmaTemplateDetails(pharmaTemplateId, pharmaTemplateDetails))

    @PostMapping("{pharmaTemplateId}/detail")
    fun savePharmaTemplateDetail(
        @PathVariable pharmaTemplateId: Long,
        @RequestBody pharmaTemplateDetail: PharmaTemplateDetail
    ) = BaseResponse(pharmaTemplateService.savePharmaTemplateDetail(pharmaTemplateId, pharmaTemplateDetail))

    @DeleteMapping("{pharmaTemplateId}/detail/{pharmaTemplateDetailId}")
    fun removePharmaTemplateDetail(
        @PathVariable pharmaTemplateId: Long,
        @PathVariable pharmaTemplateDetailId: Long
    ) = BaseResponse(pharmaTemplateService.removePharmaTemplateDetail(pharmaTemplateId, pharmaTemplateDetailId))
}