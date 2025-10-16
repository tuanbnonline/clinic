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
        WHERE mg.code ILIKE concat('%',lower(:#{#searchModel.code}),'%')
            AND mg.name ILIKE concat('%',lower(:#{#searchModel.name}),'%')
            AND mg.isDeleted = false
        ORDER BY mg.orderNum
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MenuGroup>
}

