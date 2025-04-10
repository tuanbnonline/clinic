package vn.vietlife.adminservice.business.category.config_ui.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.config_ui.dto.ConfigUIProjection
import vn.vietlife.adminservice.business.category.config_ui.entity.ConfigUI
import vn.vietlife.adminservice.business.category.config_ui.exception.ConfigUINotFoundException
import vn.vietlife.adminservice.business.category.config_ui.repository.ConfigUIRepository

@Service
class ConfigUIService(
    private val configUIRepository: ConfigUIRepository,
) {

    fun findAllMenu(): List<ConfigUIProjection> {
        return configUIRepository.findAllMenu()
    }

    fun findByCode(code: String): ConfigUI? {
        return configUIRepository.findFirstByCode(code) ?: throw ConfigUINotFoundException(
            "notFound",
            "Config UI with code $code not found"
        )
    }

    fun create(configUI: ConfigUI): ConfigUI {
        return configUIRepository.save(configUI)
    }

    fun update(id: Long, configUI: ConfigUI): ConfigUI {
        val config = configUIRepository.findById(id).get()
        return configUIRepository.save(config.apply { this.id = id })
    }

    fun delete(id: Long) {
        return configUIRepository.deleteById(id);
    }
}