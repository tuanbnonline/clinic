package vn.vietlife.adminservice.business.category.configcategory.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.configcategory.dto.ConfigCategoryProjection
import vn.vietlife.adminservice.business.category.configcategory.entity.ConfigCategory

interface ConfigCategoryRepository : JpaRepository<ConfigCategory, Long> {
    fun findFirstByCode(code: String): ConfigCategory?


    @Query("select c from ConfigCategory c")
    fun findAllMenu(): List<ConfigCategoryProjection>
}