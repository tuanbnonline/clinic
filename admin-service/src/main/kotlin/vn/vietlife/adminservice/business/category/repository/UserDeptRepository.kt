package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.UserDeptDTO
import vn.vietlife.adminservice.business.category.entity.UserDept

@Repository
interface UserDeptRepository : ICategoryRepository<UserDept> {

    @Query(
        """
        select c from UserDept c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<UserDeptDTO>
}