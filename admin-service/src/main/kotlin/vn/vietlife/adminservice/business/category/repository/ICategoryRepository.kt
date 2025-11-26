package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.repository.NoRepositoryBean
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.ICategory
import java.util.*

@NoRepositoryBean
interface ICategoryRepository<T : ICategory> : JpaRepository<T, UUID>, JpaSpecificationExecutor<T> {

    fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<out Any>

}

@NoRepositoryBean
interface ICategoryHasCodeRepository<T : ICategory> : ICategoryRepository<T>, JpaSpecificationExecutor<T> {
    fun findAllByCodeAndIsDeleted(code: String, isDeleted: Boolean = false): List<T>
    fun existsByCodeInAndIsDeleted(codes: List<String>, isDeleted: Boolean = false): Boolean

    fun existsByIdNotAndCodeAndIsDeleted(id: UUID, code: String, isDeleted: Boolean = false): Boolean
    fun existsByNameAndIsDeletedFalseAndIsActiveTrue(name: String): Boolean
}
