package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.pharma.PharmaTemplateType
import java.util.*

@Repository
interface PharmaTemplateRepositoryCustom {

    fun buildExportSqlPharmaTemplate(
        type: PharmaTemplateType?,
        pharmaTemplateName: String,
        ownerId: UUID?,
        hasAllowedIds: Boolean,
        allowedIds: List<UUID>,
        userStatus: String,
        params: MutableList<Any>
    ): String
}