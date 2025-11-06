package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.dto.request.ParacliResultTemplateDetailProjection
import vn.vietlife.paraclinicalservice.business.dto.request.ParacliResultTemplateSearchProjection
import vn.vietlife.paraclinicalservice.business.dto.request.ParacliResultTemplateSearchRequest
import vn.vietlife.paraclinicalservice.business.entity.ParacliResultTemplate
import java.util.*


@Component
class ParacliResultTemplateJDBCTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {
    val SQLfindDetailByCode = """
               SELECT hprt.id,
                    hprt.code,
                    hprt.name,
                    hprt.is_public,
                    hprt.description,
                    hprt.conclusion,
                    hprt.note,
                    hprt.is_active, 
                    jsonb_build_object(
                                   'id', hprt.owner,
                                   'code', sse_owner.code,
                                   'fullName', sse_owner.full_name
                               ) AS owner,
                    json_agg(
                        DISTINCT jsonb_build_object(
                                   'id', hprtd.service_id,
                                   'code', sss.code,
                                   'name', sss.name
                               )
                    ) AS services
            FROM hms.paracli_result_template hprt
            LEFT JOIN hms.paracli_result_template_detail hprtd ON hprtd.paracli_result_template_id=hprt.id AND hprtd.is_deleted = FALSE AND hprtd.is_active = TRUE
            LEFT JOIN system.sys_service sss ON sss.id=hprtd.service_id AND sss.is_deleted = FALSE AND sss.is_active = TRUE
            LEFT JOIN system.sys_employee sse_owner ON sse_owner.id=hprt.owner AND sse_owner.is_deleted = FALSE AND sse_owner.is_active = TRUE
            WHERE hprt.code = :code
            GROUP BY 
                hprt.id,
                hprt.code,
                hprt.name,
                hprt.is_public,
                hprt.description,
                hprt.conclusion,
                hprt.note,
                hprt.is_active,
                sse_owner.code,
    			sse_owner.full_name
            ORDER BY hprt.created_at DESC
    """.trimIndent()

    fun findDetailByCode(code: String): Optional<ParacliResultTemplateDetailProjection> {
        val result = namedParameterJdbcTemplate.query(
            SQLfindDetailByCode,
            MapSqlParameterSource()
                .addValue("code", code),
            BeanPropertyRowMapper(
                ParacliResultTemplateDetailProjection::class.java
            )
        ).firstOrNull()
        return Optional.ofNullable(result)
    }
}

@Repository
interface ParacliResultTemplateRepository : JpaRepository<ParacliResultTemplate, UUID> {
    @Query(
        value = """
            SELECT hprt.id,
            hprt.code,
            hprt.name,
            hprt.is_public,
            hprt.owner,
            hprt.created_at,
            hprt.note,
            hprt.is_active, 
            sse_owner.full_name AS ownerName,
            sse_created_by.full_name AS createdByName,
            json_agg(DISTINCT sss.name) AS serviceNames
            FROM hms.paracli_result_template hprt
            LEFT JOIN hms.paracli_result_template_detail hprtd ON hprtd.paracli_result_template_id=hprt.id AND hprtd.is_deleted = FALSE AND hprtd.is_active = TRUE
            LEFT JOIN system.sys_service sss ON sss.id=hprtd.service_id AND sss.is_deleted = FALSE AND sss.is_active = TRUE
            LEFT JOIN system.sys_employee sse_owner ON sse_owner.id=hprt.owner AND sse_owner.is_deleted = FALSE AND sse_owner.is_active = TRUE
            LEFT JOIN system.sys_employee sse_created_by ON sse_created_by.id=hprt.created_by AND sse_created_by.is_deleted = FALSE AND sse_created_by.is_active = TRUE
            WHERE
                (coalesce(:#{#searchModel.name}, NULL) IS NULL OR unaccent(hprt.name) LIKE concat('%', unaccent(:#{#searchModel.name}), '%'))
              AND (coalesce(:#{#searchModel.ownerId}, NULL) IS NULL OR hprt.owner = :#{#searchModel.ownerId})
              AND (:#{#searchModel.serviceIds.isEmpty()} OR hprtd.service_id IN :#{#searchModel.serviceIds} )
            GROUP BY 
                hprt.id,
                hprt.code,
                hprt.name,
                hprt.is_public,
                hprt.owner,
                hprt.created_at,
                hprt.note,
                hprt.is_active, 
                sse_owner.full_name,
                sse_created_by.full_name
            ORDER BY hprt.created_at DESC
        """, nativeQuery = true
    )
    fun search(
        searchModel: ParacliResultTemplateSearchRequest,
        pageable: Pageable
    ): Page<ParacliResultTemplateSearchProjection>

    @Modifying
    @Query("UPDATE ParacliResultTemplate SET isDeleted = TRUE WHERE id=:id")
    fun softDeleteById(id: UUID)

    @Query(
        value = """
            SELECT hprt.id,
            hprt.code,
            hprt.name,
            hprt.is_public,
            hprt.description,
            hprt.conclusion,
            hprt.note,
            hprt.is_active, 
            jsonb_build_object(
                           'id', hprt.owner,
                           'code', sse_owner.code,
                           'fullName', sse_owner.full_name
                       ) AS owner,
            json_agg(
                DISTINCT jsonb_build_object(
                           'id', hprtd.service_id,
                           'code', sss.code,
                           'name', sss.name
                       )
            ) AS services
            FROM hms.paracli_result_template hprt
            LEFT JOIN hms.paracli_result_template_detail hprtd ON hprtd.paracli_result_template_id=hprt.id AND hprtd.is_deleted = FALSE AND hprtd.is_active = TRUE
            LEFT JOIN system.sys_service sss ON sss.id=hprtd.service_id AND sss.is_deleted = FALSE AND sss.is_active = TRUE
            LEFT JOIN system.sys_employee sse_owner ON sse_owner.id=hprt.owner AND sse_owner.is_deleted = FALSE AND sse_owner.is_active = TRUE
            WHERE hprt.code = :code
            GROUP BY 
                hprt.id,
                hprt.code,
                hprt.name,
                hprt.is_public,
                hprt.description,
                hprt.conclusion,
                hprt.note,
                hprt.is_active,
                sse_owner.code,
    			sse_owner.full_name
            ORDER BY hprt.created_at DESC
        """, nativeQuery = true
    )
    fun getDetailDTOByCode(code: String): Optional<ParacliResultTemplateDetailProjection>

    @Query(
        value = """
            SELECT rt.*
            FROM hms.paracli_result_template rt
            LEFT JOIN hms.paracli_result_template_detail rtd ON rt.id = rtd.paracli_result_template_id
            WHERE rtd.is_deleted = FALSE
            AND rtd.is_active = TRUE 
            AND rtd.service_id = :serviceId
            AND (rt.is_public = TRUE OR rt.owner = :employeeId)
        """, nativeQuery = true
    )
    fun findAllByServiceId(serviceId: UUID, employeeId: UUID?): List<ParacliResultTemplate>
}