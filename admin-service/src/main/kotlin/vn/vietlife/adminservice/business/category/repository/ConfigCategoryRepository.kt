package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.ConfigCategoryProjection
import vn.vietlife.adminservice.business.category.entity.ConfigCategory

interface ConfigCategoryRepository : JpaRepository<ConfigCategory, Long> {
    fun findFirstByCode(code: String): ConfigCategory?


    @Query("select c from ConfigCategory c WHERE c.isActive = true")
    fun findAllMenu(): List<ConfigCategoryProjection>
}