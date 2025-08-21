package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.MenuGroup


interface MenuGroupRepository : ICategoryHasCodeRepository<MenuGroup> {
    @Query(
        """
        SELECT mg FROM MenuGroup mg
        WHERE CAST(FUNCTION('unaccent', mg.code) AS STRING) ILIKE CONCAT('%', FUNCTION('unaccent', :#{#searchModel.code}), '%')
            AND CAST(FUNCTION('unaccent', mg.name) AS STRING) ILIKE CONCAT('%', FUNCTION('unaccent', :#{#searchModel.name}), '%')
            AND mg.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MenuGroup>
}

