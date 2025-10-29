package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.StorageDTO
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.dto.response.StorageProjection
import java.util.*


@Repository
interface StorageRepository : ICategoryHasCodeRepository<Storage> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.StorageDTO(
            c,s.name,c1.name,d.name,false,c2.name
        )
        from Storage c
            left join Site s on c.siteId = s.id and s.isDeleted = false and s.isActive = true
            left join Category c1 on c1.id = c.areaId and c1.isDeleted = false and c1.isActive = true
            left join Category c2 on c2.id = c.storageGroup and c2.isDeleted = false and c2.isActive = true
            left join Department d on d.id = c.departmentId and d.isDeleted = false and d.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<StorageDTO>

    @Query(
        """
        SELECT s FROM Storage s
            LEFT JOIN Site site ON s.siteId = site.id AND site.isDeleted = false AND site.isActive = true 
            WHERE s.siteId = :siteId AND s.isDeleted = false AND s.isActive = true 
    """
    )
    fun findBySite(siteId: UUID): List<Storage>

    @Query(
        """
        SELECT s FROM Storage s
            JOIN Site site ON s.siteId = site.id AND site.isDeleted = FALSE AND site.isActive = TRUE
            JOIN StorageUser su ON s.id = su.storageId AND su.isDeleted = FALSE AND su.isActive = TRUE 
        WHERE s.siteId = :siteId AND su.userId = :userId
    """
    )
    fun findBySiteUser(siteId: UUID, userId: UUID): List<Storage>

    @Query("""
        SELECT s.id, s.code, s.name, s.site_id
        FROM system.sys_storage s
                 JOIN system.sys_storage_user su ON s.id = su.storage_id AND su.is_deleted = FALSE AND su.is_active = TRUE
        WHERE su.user_id = :userId
          AND s.is_deleted = FALSE
          AND s.is_active = TRUE
    """, nativeQuery = true)
    fun findUserStorages(userId: UUID): List<StorageProjection>
}
