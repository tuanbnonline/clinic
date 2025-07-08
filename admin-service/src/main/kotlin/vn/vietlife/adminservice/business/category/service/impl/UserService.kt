//package vn.vietlife.adminservice.business.category.service.impl
//
//import com.fasterxml.jackson.databind.ObjectMapper
//import org.springframework.stereotype.Service
//import vn.vietlife.adminservice.business.category.entity.CategoryType
//import vn.vietlife.adminservice.business.category.entity.ICategory
//import vn.vietlife.adminservice.business.category.entity.User
//import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
//import vn.vietlife.adminservice.business.category.repository.UserRepository
//import vn.vietlife.adminservice.business.category.service.ACategoryService
//
//@Service
//class UserService(
//    override val repository: UserRepository,
//    objectMapper: ObjectMapper,
//) : ACategoryService<User>(
//    repository,
//    objectMapper
//) {
//    override val categoryType: CategoryType
//        get() = CategoryType.USER
//
//    override fun create(category: CategoryType, entityDTO: Map<String, Any>): ICategory {
//        val entity: User = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as User
//        return repository.save(entity)
//    }
//
//    override fun validateCreate(entity: User): Boolean {
//        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
//            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
//        }
//        return true
//    }
//}
