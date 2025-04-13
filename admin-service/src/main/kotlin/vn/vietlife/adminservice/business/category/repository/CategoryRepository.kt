package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.CategorySearchModel
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.Category

@Repository
interface CategoryRepository : ICategoryRepository<Category> {


    @Query(
        """
        select c from Category c
        where (coalesce(:#{#searchModel.code},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<Category>


    @Query(
        """
        select c from Category c 
            join GroupCategory gc on c.groupCode = gc.code
        where (coalesce(:#{#searchModel.groupCode},null) is null or :#{#searchModel.groupCode} = c.groupCode )
        and c.isDeleted = false
        and c.isActive = true
        and gc.isDeleted = false
        and gc.isActive = true
    """
    )
    fun searchDetail(searchModel: CategorySearchModel, pageable: Pageable): Page<Category>
}