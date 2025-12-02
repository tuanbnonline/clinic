package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.pharma.PharmaTemplateType
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.PharmaTemplateWithDetails
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTemplateProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail
import vn.vietlife.pharmaservice.business.pharma.exception.PharmaTemplateDetailNotFoundException
import vn.vietlife.pharmaservice.business.pharma.exception.PharmaTemplateNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTemplateDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTemplateRepository
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
class PharmaTemplateService(
    private val pharmaTemplateRepository: PharmaTemplateRepository,
    private val pharmaTemplateDetailRepository: PharmaTemplateDetailRepository,
) {
    fun searchOutpatientPrescriptionTemplate(
        pharmaTemplateName: String,
        ownerId: UUID?,
        pageable: Pageable
    ): Page<PharmaTemplateProjection> {
        return pharmaTemplateRepository.searchPharmaTemplate(
            PharmaTemplateType.OUTPATIENT_PRESCRIPTION,
            StringFormat.addWildcards(pharmaTemplateName),
            ownerId,
            UserStatus.ACTIVE.name,
            pageable
        )
    }

    fun savePharmaTemplate(pharmaTemplate: PharmaTemplate): PharmaTemplate {
        return pharmaTemplateRepository.save(pharmaTemplate)
    }

    fun getPharmaTemplate(pharmaTemplateId: UUID): PharmaTemplate {
        return pharmaTemplateRepository.findById(pharmaTemplateId).orElseThrow {
            PharmaTemplateNotFoundException("pharmaTemplateNotFound", "Pharma Template Not Found")
        }
    }

    fun deletePharmaTemplate(pharmaTemplateId: UUID): PharmaTemplate {
        val pharmaTemplate = pharmaTemplateRepository.findById(pharmaTemplateId).orElseThrow {
            PharmaTemplateNotFoundException("pharmaTemplateNotFound", "Pharma Template Not Found")
        }
        pharmaTemplate.isDeleted = true

        return pharmaTemplateRepository.save(pharmaTemplate)
    }

    fun getPharmaTemplateDetails(pharmaTemplateId: UUID, pageable: Pageable) =
        pharmaTemplateDetailRepository.getPharmaTemplateDetails(pharmaTemplateId, pageable)

    fun savePharmaTemplateDetails(
        pharmaTemplateId: UUID,
        pharmaTemplateDetails: List<PharmaTemplateDetail>
    ): List<PharmaTemplateDetail> {
        val savedPharmaTemplateDetails = pharmaTemplateDetailRepository.findByPharmaTemplateId(pharmaTemplateId)
        savedPharmaTemplateDetails.forEach { it.isDeleted = true }
        pharmaTemplateDetailRepository.saveAll(pharmaTemplateDetails)

        pharmaTemplateDetails.forEach { it.pharmaTemplateId = pharmaTemplateId }

        return pharmaTemplateDetailRepository.saveAll(pharmaTemplateDetails)
    }

    fun savePharmaTemplateDetail(
        pharmaTemplateId: UUID,
        pharmaTemplateDetail: PharmaTemplateDetail
    ): PharmaTemplateDetail {
        return pharmaTemplateDetailRepository.save(pharmaTemplateDetail)
    }

    fun removePharmaTemplateDetail(pharmaTemplateId: UUID, pharmaTemplateDetailId: UUID): PharmaTemplateDetail {
        val pharmaTemplateDetail =
            pharmaTemplateDetailRepository.findByPharmaTemplateIdAndId(pharmaTemplateId, pharmaTemplateDetailId)
                ?: throw PharmaTemplateDetailNotFoundException(
                    "pharmaTemplateDetailNotFound",
                    "Pharma Template Detail Not Found"
                )

        pharmaTemplateDetail.isDeleted = true
        return pharmaTemplateDetailRepository.save(pharmaTemplateDetail)
    }

    fun savePharmaTemplateWithDetails(pharmaTemplateWithDetails: PharmaTemplateWithDetails): PharmaTemplateWithDetails {
        val pharmaTemplate = savePharmaTemplate(pharmaTemplateWithDetails.pharmaTemplate)
        pharmaTemplateWithDetails.details.forEach { it.pharmaTemplateId = pharmaTemplate.id }
        val pharmaTemplateDetails = pharmaTemplateDetailRepository.saveAll(pharmaTemplateWithDetails.details)

        return PharmaTemplateWithDetails(pharmaTemplate, pharmaTemplateDetails)
    }
}