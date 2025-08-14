package vn.vietlife.adminservice.business.category.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.ConfigCategoryProjection
import vn.vietlife.adminservice.business.category.entity.ConfigCategory
import vn.vietlife.adminservice.business.category.exception.ConfigCategoryNotFoundException
import vn.vietlife.adminservice.business.category.repository.ConfigCategoryRepository
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
class ConfigCategoryService(
    private val configCategoryRepository: ConfigCategoryRepository,
) {

    fun search(code: String, label: String, pageable: Pageable): Page<ConfigCategory> {
        val codeQuery = StringFormat.addWildcards(code)
        val labelQuery = StringFormat.addWildcards(label)
        return configCategoryRepository.findByCodeLikeIgnoreCaseAndLabelLikeIgnoreCaseOrderByCode(
            codeQuery,
            labelQuery,
            pageable
        )
    }


    fun findAllMenus(): List<ConfigCategoryProjection> {
        return configCategoryRepository.findAllMenus()
    }

    fun findAllActiveMenu(): List<ConfigCategoryProjection> {
        return configCategoryRepository.findAllActiveMenus()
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

    fun update(id: UUID, configCategory: ConfigCategory): ConfigCategory {
        val config = configCategoryRepository.findById(id).get()
        return configCategoryRepository.save(config.apply { this.id = id })
    }

    fun delete(id: UUID) {
        return configCategoryRepository.deleteById(id);
    }

    fun toggleStatus(id: UUID): ConfigCategory {
        val config = configCategoryRepository.findById(id).get()
        return configCategoryRepository.save(config.apply { this.isActive = !this.isActive!! })
    }
}