package vn.vietlife.adminservice.mobile.business.repository.impl

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.mobile.business.dto.request.SearchSiteRequest
import jakarta.persistence.Tuple
import vn.vietlife.adminservice.mobile.business.dto.response.SearchSiteResponse
import vn.vietlife.adminservice.mobile.business.repository.SiteRepositoryCustom
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class SiteRepositoryCustomImpl(
    @PersistenceContext
    private val entityManager: EntityManager
): SiteRepositoryCustom {

    override fun search(
        search: SearchSiteRequest,
        pageable: Pageable
    ): Page<SearchSiteResponse> {

        val qb = NativeQueryBuilder()

        qb.select("""
        SELECT
            site.id AS id,
            site.code AS code,
            site.name AS name,
            site.description AS description,
            site.is_active AS isActive,
            site.order_num AS orderNum,
            category_type.id AS siteTypeId,
            category_type.name AS siteTypeName,
            category_area.id AS areaId,
            category_area.name AS areaName,
            site.full_name AS fullName,
            site.document_name AS documentName,
            site.full_add AS fullAdd,
            site.email AS email,
            site.fax_number AS faxNumber,
            site.phone_number AS phoneNumber,
            administrative_division.full_name AS provinceName,
            site.created_at as createdAt
    """)

        qb.from("FROM system.sys_site site")

        qb.join("""
        LEFT JOIN system.sys_category category_type
               ON site.site_type_id = category_type.id
              AND category_type.is_deleted = false
              AND category_type.is_active = true
    """)

        qb.join("""
        LEFT JOIN system.sys_category category_area
               ON site.area_id = category_area.id
              AND category_area.is_deleted = false
              AND category_area.is_active = true
    """)

        qb.join("""
        LEFT JOIN system.sys_administrative_division administrative_division
               ON site.province_id = administrative_division.id
              AND administrative_division.is_deleted = false
              AND administrative_division.is_active = true
    """)

        qb.where("site.is_deleted = false")

        if (!search.name.isNullOrBlank()) {
            qb.where("unaccent(site.name) ILIKE unaccent(:name)")
                .param("name", "%${search.name}%")
        }

        if (!search.code.isNullOrBlank()) {
            qb.where("unaccent(site.code) ILIKE unaccent(:code)")
                .param("code", "%${search.code}%")
        }

        if (search.isActive != null) {
            qb.where("site.is_active = :isActive")
                .param("isActive", search.isActive!!)
        }

        qb.orderBy("site.order_num DESC, site.created_at DESC, site.id DESC")

        val queryData = qb.buildDataQuery()
        val queryCount = qb.buildCountQuery()

        // DATA
        val query = entityManager.createNativeQuery(queryData, Tuple::class.java)
        qb.params.forEach { (k, v) -> query.setParameter(k, v) }

        query.firstResult = pageable.offset.toInt()
        query.maxResults = pageable.pageSize

        val content = query.resultList.map {
            SearchSiteResponse.from(it as Tuple)
        }

        // COUNT
        val countQuery = entityManager.createNativeQuery(queryCount)
        qb.params.forEach { (k, v) -> countQuery.setParameter(k, v) }

        val total = (countQuery.singleResult as Number).toLong()

        return PageImpl(content, pageable, total)
    }

}