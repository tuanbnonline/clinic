package vn.vietlife.adminservice.business.category.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository

@Service
abstract class ACategoryService<T : ICategory>(
    private val repository: ICategoryRepository<T>,
) {
    abstract val categoryType: CategoryType

    fun findAll(): List<T> = repository.findAll()

    fun findById(id: Long): T =
        repository.findById(id).orElseThrow { Exception("Not found") }

    fun create(category: CategoryType, entityDTO: Map<String, Any>): ICategory {
        val objectMapper = ObjectMapper()
        val entity: ICategory = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java)
        return repository.save(entity as T)
    }

    fun update(category: CategoryType, id: Long, entityDTO: Map<String, Any>): ICategory {
        val objectMapper = ObjectMapper()
        val entity = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java)
        return repository.save(entity.apply { this.id = id } as T)
    }

    fun deleteById(id: Long) = repository.deleteById(id)
}
