package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class VoucherRepositoryCustomImpl: VoucherRepositoryCustom {

    override fun buildExportSql(search: SearchVoucherRequest): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select(
            """
                voucherType.name as typeName,
                v.code as code,
                v.name as name,
                v.id as id
                """
        )

        qb.from("hms.voucher v")

        qb.join(
            """
                LEFT JOIN system.sys_category voucherType 
                    ON voucherType.id = v.type 
                    AND voucherType.is_active = true 
                    AND voucherType.is_deleted = false
                """
        )

        qb.where("v.is_active = true")
            .where("v.is_deleted = false")
            .like("v.code", search.voucherCode)
            .likeUnaccent("v.name", search.voucherName)
            .eq("v.type", search.voucherTypeId)

        return qb.buildDataQuery()
    }

}