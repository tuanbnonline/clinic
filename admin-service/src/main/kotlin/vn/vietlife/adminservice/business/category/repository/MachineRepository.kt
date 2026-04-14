package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.MachineSearchModel
import vn.vietlife.adminservice.business.category.dto.response.LabMachineDTO
import vn.vietlife.adminservice.business.category.dto.response.MachineRes
import vn.vietlife.adminservice.business.category.dto.response.ModalityInfor
import vn.vietlife.adminservice.business.category.entity.Machine
import java.util.*


@Repository
interface MachineRepository : ICategoryHasCodeRepository<Machine> {

    @Query(
        """
        SELECT 
            manchine.id,
            manchine.code,
            manchine.name,
        
            manchine.site_id AS siteId,
            site.code AS siteCode,
            site.name AS siteName,
        
            manchine.type_id AS typeId,
            category.code AS typeCode,
            category.name AS typeName,
        
            manchine.group_id AS groupId,
            category_group.code AS groupCode,
            category_group.name AS groupName,
        
            manchine.code_lis AS codeLis,
            manchine.is_active AS isActive,
        
            manchine.is_lease AS isLease,
            manchine.code_account AS codeAccount,
            manchine.manufacture AS manufacture

        FROM system.sys_machine manchine

        LEFT JOIN system.sys_category category
            ON manchine.type_id = category.id

        LEFT JOIN system.sys_category category_group
            ON manchine.group_id = category_group.id

        LEFT JOIN system.sys_site site
            ON site.id = manchine.site_id

        WHERE
            manchine.is_deleted = false
            AND manchine.is_active = true
            
        AND (coalesce(:#{#searchModel.name}, NULL) IS NULL OR LOWER(manchine.name) LIKE CONCAT('%', LOWER(:#{#searchModel.name}), '%'))
        AND (coalesce(:#{#searchModel.code}, NULL) IS NULL OR LOWER(manchine.code) LIKE CONCAT('%', LOWER(:#{#searchModel.code}), '%'))
        AND (coalesce(:#{#searchModel.typeId}, NULL) IS NULL OR manchine.type_id = :#{#searchModel.typeId})
        AND (coalesce(:#{#searchModel.siteId}, NULL) IS NULL OR site.id = :#{#searchModel.siteId})
        ORDER BY manchine.order_num, manchine.last_updated_at DESC NULLS LAST 
    """,
        nativeQuery = true
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<LabMachineDTO>

    @Query(
        """
        from Machine c
            left join Category c1 on c.siteId = c1.id and c1.isDeleted = false and c1.isActive = true
            left join Category c2 on c.typeId = c2.id and c2.isDeleted = false and c2.isActive = true
            left join Category c3 on c.groupId = c3.id and c3.isDeleted = false and c3.isActive = true
        where 
         (coalesce(:#{#searchModel.name},null) is null or unaccent(c.name) ilike concat('%',unaccent(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.codeLis},null) is null or unaccent(c.codeLis) ilike concat('%',unaccent(:#{#searchModel.codeLis}),'%'))
        and (coalesce(:#{#searchModel.typeCode},null) is null or unaccent(c2.code) like concat('%',unaccent(:#{#searchModel.typeCode}),'%'))
        and (coalesce(:#{#searchModel.groupCode},null) is null or unaccent(c3.code) like concat('%',unaccent(:#{#searchModel.groupCode}),'%'))
        and c.isDeleted = false and c.isActive = true
    """
    )
    fun search(searchModel: MachineSearchModel, pageable: Pageable): Page<Machine>

    @Query(
        """
        SELECT  sm.id     AS machineId,
                sm.code   AS code,
                sm.name   AS name,
                sm.codeLis AS codeLis
        FROM Machine sm
                 LEFT JOIN ServiceMachine csm ON sm.groupId = csm.machineGroupId
        WHERE sm.isDeleted = FALSE
          AND sm.isActive = TRUE
          AND csm.serviceId = :serviceId
          AND csm.serviceGroupId = :serviceGroupId
          AND sm.siteId = :siteId
    """
    )
    fun findAllByServiceIdAndServiceGroupId(serviceId: UUID, serviceGroupId: UUID, siteId: UUID?): List<MachineRes>

    @Query(
        """
        SELECT  sm.id     AS machineId,
                sm.code   AS code,
                sm.name   AS name
        FROM Machine sm
                 LEFT JOIN ServiceMachine csm ON sm.groupId = csm.machineGroupId AND csm.isDeleted = FALSE AND csm.isActive = TRUE
        WHERE sm.isDeleted = FALSE
          AND sm.isActive = TRUE
          AND csm.serviceGroupId = :serviceGroupId
          AND sm.siteId = :siteId
    """
    )
    fun findAllByServiceGroupIdAndSiteId(serviceGroupId: UUID, siteId: UUID): List<MachineRes>

    @Query(
        """
        SELECT sm.code         AS hisCode,
            sm.name         AS modalityName,
            g_type.code     AS group
        FROM system.sys_machine sm
         LEFT JOIN system.sys_category c_type
                   ON sm.type_id = c_type.id AND c_type.is_deleted = FALSE AND c_type.is_active = TRUE
         LEFT JOIN system.sys_category g_type
                   ON sm.group_id = g_type.id AND g_type.is_deleted = FALSE AND g_type.is_active = TRUE
        WHERE sm.is_deleted = FALSE
        AND sm.is_active = TRUE
        AND c_type.code = 'MCDHA'
    """, nativeQuery = true
    )
    fun getListMachineToPacs(): List<ModalityInfor>

    @Query("""
    SELECT EXISTS(
        SELECT 1 FROM system.sys_machine c
        WHERE c.is_deleted = false
          AND LOWER(c.code) = LOWER(:code)
          AND (:id IS NULL OR c.id <> :id)
    )
""", nativeQuery = true)
    fun existsByCode(
        code: String,
        id: UUID? = null
    ): Boolean


    @Query("""
    SELECT EXISTS(
        SELECT 1 FROM system.sys_machine c
        WHERE c.is_deleted = false
          AND LOWER(c.name) = LOWER(:name)
          AND (:id IS NULL OR c.id <> :id)
    )
""", nativeQuery = true)
    fun existsByName(
        name: String,
        id: UUID? = null
    ): Boolean

    @Query(
        """
        SELECT 
            manchine.id,
            manchine.code,
            manchine.name,
        
            manchine.site_id AS siteId,
            site.code AS siteCode,
            site.name AS siteName,
        
            manchine.type_id AS typeId,
            category.code AS typeCode,
            category.name AS typeName,
        
            manchine.group_id AS groupId,
            category_group.code AS groupCode,
            category_group.name AS groupName,
        
            manchine.code_lis AS codeLis,
            manchine.is_active AS isActive,
        
            manchine.is_lease AS isLease,
            manchine.code_account AS codeAccount,
            manchine.manufacture AS manufacture

        FROM system.sys_machine manchine

        LEFT JOIN system.sys_category category
            ON manchine.type_id = category.id

        LEFT JOIN system.sys_category category_group
            ON manchine.group_id = category_group.id

        LEFT JOIN system.sys_site site
            ON site.id = manchine.site_id

        WHERE
            manchine.is_deleted = false
            AND manchine.is_active = true
            AND manchine.site_id = :siteId
            
        AND (coalesce(:#{#searchModel.name}, NULL) IS NULL OR LOWER(manchine.name) LIKE CONCAT('%', LOWER(:#{#searchModel.name}), '%'))
        AND (coalesce(:#{#searchModel.code}, NULL) IS NULL OR LOWER(manchine.code) LIKE CONCAT('%', LOWER(:#{#searchModel.code}), '%'))
        AND (coalesce(:#{#searchModel.typeId}, NULL) IS NULL OR manchine.type_id = :#{#searchModel.typeId})
        AND (coalesce(:#{#searchModel.siteId}, NULL) IS NULL OR site.id = :#{#searchModel.siteId})
        ORDER BY manchine.order_num, manchine.last_updated_at DESC NULLS LAST 
    """,
        nativeQuery = true
    )
    fun searchCommonCustom(siteId: UUID?, searchModel: SearchModel, pageable: Pageable): Page<LabMachineDTO>

    @Query("""
        SELECT m FROM Machine m
            JOIN Category c ON m.typeId = c.id AND c.isDeleted = FALSE AND c.isActive = TRUE
        WHERE c.code = :machineTypeCode AND m.isDeleted = FALSE AND m.isActive = TRUE
    """)
    fun findTestingMachines(machineTypeCode: String): List<Machine>
}
