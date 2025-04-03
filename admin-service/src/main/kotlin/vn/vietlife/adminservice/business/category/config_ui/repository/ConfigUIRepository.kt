package vn.vietlife.adminservice.business.category.config_ui.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.config_ui.dto.ConfigUIProjection
import vn.vietlife.adminservice.business.category.config_ui.entity.ConfigUI

interface ConfigUIRepository : JpaRepository<ConfigUI, Long> {
    fun findFirstByCode(code: String): ConfigUI?


    @Query("select c from ConfigUI c")
    fun findAllMenu(): List<ConfigUIProjection>
}