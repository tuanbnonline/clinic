package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.constant.PharmaTemplateType
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTemplateProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTemplateDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTemplateRepository
import vn.vietlife.utils.string.StringFormat

@Service
class PharmaTemplateService(
    private val pharmaTemplateRepository: PharmaTemplateRepository,
    private val pharmaTemplateDetailRepository: PharmaTemplateDetailRepository,
) {
    fun searchOutpatientPrescriptionTemplate(
        pharmaTemplateName: String,
        ownerId: Long?,
        pageable: Pageable
    ): Page<PharmaTemplateProjection> {
        val name = StringFormat.addWildcards(pharmaTemplateName)
        return pharmaTemplateRepository.searchPharmaTemplate(
            PharmaTemplateType.OUTPATIENT_PRESCRIPTION,
            name,
            ownerId,
            pageable
        )
    }

    fun savePharmaTemplate(pharmaTemplate: PharmaTemplate): PharmaTemplate {
        return pharmaTemplateRepository.save(pharmaTemplate)
    }

    fun getPharmaTemplateDetails(pharmaTemplateId: Long) =
        pharmaTemplateDetailRepository.getPharmaTemplateDetails(pharmaTemplateId)

    fun savePharmaTemplateDetails(
        pharmaTemplateId: Long,
        pharmaTemplateDetails: List<PharmaTemplateDetail>
    ): List<PharmaTemplateDetail> {
        val savedPharmaTemplateDetails = pharmaTemplateDetailRepository.findByPharmaTemplateId(pharmaTemplateId)
        savedPharmaTemplateDetails.forEach { it.isDeleted = true }
        pharmaTemplateDetailRepository.saveAll(pharmaTemplateDetails)

        pharmaTemplateDetails.forEach { it.pharmaTemplateId = pharmaTemplateId }

        return pharmaTemplateDetailRepository.saveAll(pharmaTemplateDetails)

    }
}