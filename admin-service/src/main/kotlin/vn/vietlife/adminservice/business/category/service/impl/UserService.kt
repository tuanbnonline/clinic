package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.adminservice.business.category.repository.UserRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class UserService(repository: UserRepository, objectMapper: ObjectMapper) : ACategoryService<User>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.USER
}
