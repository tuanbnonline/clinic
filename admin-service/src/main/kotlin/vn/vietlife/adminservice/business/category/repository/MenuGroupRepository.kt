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
        WHERE function('unaccent', mg.code) ILIKE concat('%',function('unaccent', :#{#searchModel.code}),'%')
            AND function('unaccent', mg.name) ILIKE concat('%',function('unaccent', :#{#searchModel.name}),'%')
            AND mg.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MenuGroup>
}

