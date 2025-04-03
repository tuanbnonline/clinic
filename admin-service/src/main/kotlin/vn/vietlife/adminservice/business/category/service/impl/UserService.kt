package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.adminservice.business.category.repository.UserRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class UserService(
    repository: UserRepository,
    objectMapper: ObjectMapper,
    private val passwordEncoder: PasswordEncoder
) : ACategoryService<User>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.USER

    override fun create(category: CategoryType, entityDTO: Map<String, Any>): ICategory {
        val entity: User = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as User
        entity.apply { this.password = passwordEncoder.encode(this.password) }
        return repository.save(entity)
    }
}
