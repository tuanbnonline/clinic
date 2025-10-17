package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplate
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTemplateDetail

data class PharmaTemplateWithDetails(
    val pharmaTemplate: PharmaTemplate,
    val details: List<PharmaTemplateDetail>
)