package vn.vietlife.adminservice.business.category.config_ui.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.config_ui.entity.ConfigUI

interface ConfigUIRepository : JpaRepository<ConfigUI, Long> {
    fun findFirstByCode(code: String): ConfigUI?

}