package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.NoRepositoryBean
import vn.vietlife.adminservice.business.category.entity.ICategory

@NoRepositoryBean
interface ICategoryRepository<T : ICategory> : JpaRepository<T, Long> {

}
