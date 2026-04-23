package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class MembershipCardRepositoryCustomImpl: MembershipCardRepositoryCustom {

    override fun buildExportSql(search: SearchMembershipCardDTO): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select(
            """
                mc.*,
                cardType.name AS typeName
            """
        )

        qb.from("hms.membership_card mc")

        qb.join(
            """
                LEFT JOIN system.sys_category cardType 
                    ON cardType.id = mc.type 
                    AND cardType.is_active = true 
                    AND cardType.is_deleted = false
            """
        )

        qb.where("mc.is_active = true")
        .where("mc.is_deleted = false")
        .eq("mc.id", search.membershipCardId)
        .likeUnaccent("mc.code", search.cardCode)
        .likeUnaccent("mc.name", search.cardName)
        .eq("mc.type", search.cardTypeId)

        return qb.buildDataQuery()
    }

}