package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.ConfigCategoryProjection
import vn.vietlife.adminservice.business.category.entity.ConfigCategory
import vn.vietlife.adminservice.business.category.exception.ConfigCategoryNotFoundException
import vn.vietlife.adminservice.business.category.repository.ConfigCategoryRepository

@Service
class ConfigCategoryService(
    private val configCategoryRepository: ConfigCategoryRepository,
) {

    fun findAllMenu(): List<ConfigCategoryProjection> {
        return configCategoryRepository.findAllMenu()
    }

    fun findByCode(code: String): ConfigCategory? {
        return configCategoryRepository.findFirstByCode(code) ?: throw ConfigCategoryNotFoundException(
            "notFound",
            "Config UI with code $code not found"
        )
    }

    fun create(configCategory: ConfigCategory): ConfigCategory {
        return configCategoryRepository.save(configCategory)
    }

    fun update(id: Long, configCategory: ConfigCategory): ConfigCategory {
        val config = configCategoryRepository.findById(id).get()
        return configCategoryRepository.save(config.apply { this.id = id })
    }

    fun delete(id: Long) {
        return configCategoryRepository.deleteById(id);
    }
}