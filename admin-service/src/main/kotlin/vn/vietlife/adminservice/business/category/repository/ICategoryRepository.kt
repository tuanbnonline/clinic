package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.NoRepositoryBean
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.ICategory

@NoRepositoryBean
interface ICategoryRepository<T : ICategory> : JpaRepository<T, Long> {

    fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<out Any>

}

@NoRepositoryBean
interface ICategoryHasCodeRepository<T : ICategory> : ICategoryRepository<T> {
    fun findAllByCodeAndIsDeleted(code: String, isDeleted: Boolean = false): List<T>

    fun existsByIdAndCodeAndIsDeleted(id: Long, code: String, isDeleted: Boolean = false): Boolean
}
