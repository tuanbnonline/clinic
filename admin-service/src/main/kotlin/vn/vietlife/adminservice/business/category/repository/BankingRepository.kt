package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.Banking

interface BankingRepository : ICategoryRepository<Banking> {
    @Query(
        """
        select new vn.vietlife.adminservice.business.category.entity.Banking(b,c)
        from Banking b
            left join Category c on b.bankId = c.id and c.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.siteId},null) is null or b.siteId = :#{#searchModel.siteId})
        and (coalesce(:#{#searchModel.categoryId},null) is null or b.bankId = :#{#searchModel.categoryId})
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<Banking>
}