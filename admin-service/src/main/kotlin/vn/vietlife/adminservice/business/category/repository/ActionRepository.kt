package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.Action


interface ActionRepository : ICategoryHasCodeRepository<Action> {
    @Query(
        """
        SELECT a FROM Action a
        WHERE a.isDeleted = false AND a.isActive = true 
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<Action>
    fun findAllByIsDeleted(isDeleted: Boolean): MutableList<Action>
    fun findByCode(code: String): Action?
}