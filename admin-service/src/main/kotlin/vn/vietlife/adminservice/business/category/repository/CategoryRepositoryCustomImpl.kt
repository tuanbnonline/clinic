package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class CategoryRepositoryCustomImpl: CategoryRepositoryCustom {

    override fun buildExportSql(search: SearchModel): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select("""
                c.id,
                c.code,
                c.name,
                c.is_active as isActive,
                c.is_default as isDefault,
                c.description,
                c.order_num as orderNum,
                gc.name as groupName,
                pc.name as parentName
            """.trimIndent()
        )

        qb.from("""
            system.sys_category c
            LEFT JOIN system.sys_group_category gc 
                ON c.group_id = gc.id 
                AND gc.is_deleted = false 
                AND gc.is_active = true
            LEFT JOIN system.sys_category pc 
                ON c.parent_id = pc.id 
                AND pc.is_deleted = false 
                AND pc.is_active = true
        """.trimIndent()
        )

        qb.where("c.is_deleted = false")

        qb.likeUnaccent("c.name", search.name)
            .likeUnaccent("c.code", search.code)
            .eq("c.group_id", search.groupId)

        return qb.buildDataQuery()
    }
}