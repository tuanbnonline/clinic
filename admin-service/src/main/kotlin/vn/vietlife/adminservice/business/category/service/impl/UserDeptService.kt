package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.response.DeptSearchResponse
import vn.vietlife.adminservice.business.category.dto.response.DeptSearchRequest
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.UserDept
import vn.vietlife.adminservice.business.category.repository.UserDeptRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class UserDeptService(
    override val repository: UserDeptRepository,
    objectMapper: ObjectMapper
) : ACategoryService<UserDept>(repository, objectMapper) {


    override val categoryType: CategoryType
        get() = CategoryType.USER_DEPT

    fun search(searchRequest: DeptSearchRequest, pageable: Pageable): Page<DeptSearchResponse> {
        return repository.search(searchRequest, pageable)
    }
}
