package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.ConfigCategoryProjection
import vn.vietlife.adminservice.business.category.entity.ConfigCategory
import java.util.*

interface ConfigCategoryRepository : JpaRepository<ConfigCategory, UUID> {
    fun findByCodeLikeIgnoreCaseAndLabelLikeIgnoreCaseOrderByCode(
        code: String,
        label: String,
        pageable: Pageable
    ): Page<ConfigCategory>

    fun findFirstByCode(code: String): ConfigCategory?

    @Query("SELECT c FROM ConfigCategory c ORDER BY c.code")
    fun findAllMenus(): List<ConfigCategoryProjection>

    @Query("SELECT c FROM ConfigCategory c WHERE c.isActive = true ORDER BY c.code")
    fun findAllActiveMenus(): List<ConfigCategoryProjection>
}