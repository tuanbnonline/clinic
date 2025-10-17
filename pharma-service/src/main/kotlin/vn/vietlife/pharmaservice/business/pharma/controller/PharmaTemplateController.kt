package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.pharma.dto.request.PharmaTemplateWithDetails
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail
import vn.vietlife.pharmaservice.business.pharma.service.PharmaTemplateService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/pharma-templates")
class PharmaTemplateController(
    private val pharmaTemplateService: PharmaTemplateService
) {
    @GetMapping("outpatient-prescriptions")
    fun searchOutpatientPrescriptionTemplate(
        pharmaTemplateName: String,
        ownerId: UUID?,
        pageable: Pageable
    ) = BaseResponse(pharmaTemplateService.searchOutpatientPrescriptionTemplate(pharmaTemplateName, ownerId, pageable))

    @PostMapping("")
    fun savePharmaTemplate(@RequestBody pharmaTemplate: PharmaTemplate) =
        BaseResponse(pharmaTemplateService.savePharmaTemplate(pharmaTemplate))

    @GetMapping("/{pharmaTemplateId}")
    fun getPharmaTemplate(@PathVariable pharmaTemplateId: UUID) =
        BaseResponse(pharmaTemplateService.getPharmaTemplate(pharmaTemplateId))

    @GetMapping("{pharmaTemplateId}/details")
    fun getPharmaTemplateDetails(
        @PathVariable pharmaTemplateId: UUID,
        pageable: Pageable
    ) = BaseResponse(pharmaTemplateService.getPharmaTemplateDetails(pharmaTemplateId, pageable))

    @PostMapping("{pharmaTemplateId}/details")
    fun savePharmaTemplateDetails(
        @PathVariable pharmaTemplateId: UUID,
        @RequestBody pharmaTemplateDetails: List<PharmaTemplateDetail>
    ) = BaseResponse(pharmaTemplateService.savePharmaTemplateDetails(pharmaTemplateId, pharmaTemplateDetails))

    @PostMapping("{pharmaTemplateId}/detail")
    fun savePharmaTemplateDetail(
        @PathVariable pharmaTemplateId: UUID,
        @RequestBody pharmaTemplateDetail: PharmaTemplateDetail
    ) = BaseResponse(pharmaTemplateService.savePharmaTemplateDetail(pharmaTemplateId, pharmaTemplateDetail))

    @DeleteMapping("{pharmaTemplateId}/detail/{pharmaTemplateDetailId}")
    fun removePharmaTemplateDetail(
        @PathVariable pharmaTemplateId: UUID,
        @PathVariable pharmaTemplateDetailId: UUID
    ) = BaseResponse(pharmaTemplateService.removePharmaTemplateDetail(pharmaTemplateId, pharmaTemplateDetailId))

    @PostMapping("with-details")
    fun savePharmaTemplateWithDetails(@RequestBody pharmaTemplateWithDetails: PharmaTemplateWithDetails) =
        BaseResponse(pharmaTemplateService.savePharmaTemplateWithDetails(pharmaTemplateWithDetails))
}