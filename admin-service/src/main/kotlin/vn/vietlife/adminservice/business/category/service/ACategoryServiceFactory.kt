package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType

@Service
class ACategoryServiceFactory(
    private val services: List<ACategoryService<*>>
) {
    fun getService(category: CategoryType): ACategoryService<*> {
        return services.firstOrNull { it.categoryType == category }
            ?: throw Exception("no service for category $category")
    }
}