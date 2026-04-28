package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class ExamReasonRepositoryCustomImpl: ExamReasonRepositoryCustom {

    override fun buildExportSql(search: SearchModel): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select("""
                er.id,
                er.code,
                er.name,
                er.is_active as isActive,
                er.description,
                er.order_num as orderNum
            """
        )

        qb.from("system.sys_exam_reason er")

        qb.where("er.is_deleted = false")

        qb.likeUnaccent("er.name", search.name)
            .likeUnaccent("er.code", search.code)
            .keywordUnaccent(search.keyword, "er.name", "er.code")
            .eq("er.id", search.id)
            .`in`("er.id", search.ids)

        return qb.buildDataQuery()
    }

}
