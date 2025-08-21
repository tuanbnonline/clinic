package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.StorageDTO
import vn.vietlife.adminservice.business.category.entity.Storage
import java.util.*


@Repository
interface StorageRepository : ICategoryHasCodeRepository<Storage> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.StorageDTO(
            c,s.name,c1.name,d.name,false,c2.name
        )
        FROM Storage c
            LEFT JOIN Site s ON c.siteId = s.id AND s.isDeleted = false AND s.isActive = true
            LEFT JOIN Category c1 ON c1.id = c.areaId AND c1.isDeleted = false AND c1.isActive = true
            LEFT JOIN Category c2 ON c2.id = c.storageGroup AND c2.isDeleted = false AND c2.isActive = true
            LEFT JOIN Department d ON d.id = c.departmentId AND d.isDeleted = false AND d.isActive = true
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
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
}
