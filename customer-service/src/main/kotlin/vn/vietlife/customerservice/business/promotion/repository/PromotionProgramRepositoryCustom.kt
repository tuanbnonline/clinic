package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import java.util.UUID

@Repository
interface PromotionProgramRepositoryCustom {

    fun buildExportSql(
        search: SearchPromotionProgramDTO,
        siteIdLogin: UUID?
    ): Pair<String, List<Any>>

}