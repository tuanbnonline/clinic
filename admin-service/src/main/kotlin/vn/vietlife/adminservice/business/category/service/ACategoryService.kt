package vn.vietlife.adminservice.business.category.service

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.category.repository.findAllActive
import vn.vietlife.adminservice.business.category.repository.findAllActiveIdIn
import vn.vietlife.adminservice.business.category.repository.findByCode
import vn.vietlife.adminservice.constant.MAX_PAGE_SIZE_EXPORT
 import vn.vietlife.service.BaseExportService
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.HttpResponseUtil
import vn.vietlife.utils.RequestUtils
import java.io.OutputStream
import java.util.*

@Service
abstract class ACategoryService<T : ICategory>(
    protected val repository: ICategoryRepository<T>,
    protected val objectMapper: ObjectMapper,

    ) {

    @Autowired
    protected lateinit var reqUtils: RequestUtils

    @Autowired
    protected lateinit var jdbcExcelExportServiceCategory: JdbcExcelExportService

    @Autowired
    protected lateinit var jdbcStreamingServiceCategory: JdbcStreamingService

    abstract val categoryType: CategoryType
    fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<out Any>? {
        return repository.searchCommon(searchModel, pageable)
    }

    //Validate
    fun validateFindById(id: UUID): Boolean = true
    fun validateFindByCode(code: String): Boolean = true
    fun validateCreate(entity: T): Boolean {

        return true
    }

    fun validateUpdate(id: UUID, entity: T): Boolean = true
    fun validateDelete(id: UUID): Boolean = true

    fun findAll(): List<T> = repository.findAll()

    fun findAllActive(): List<BaseCategory> {
        val list = repository.findAllActive(
            categoryType.categoryClass,
        ) { entity ->
            if (Employee::class.java.isAssignableFrom(categoryType.categoryClass.java)) {
                BaseCategory(entity as Employee)
            } else {
                objectMapper.convertValue(entity, BaseCategory::class.java)
            }
        }

        return list
    }

    fun findAllActiveIdIn(ids: List<UUID>): List<BaseCategory> {
        val list = repository.findAllActiveIdIn(
            categoryType.categoryClass,
            ids
        ) { entity ->
            if (Employee::class.java.isAssignableFrom(categoryType.categoryClass.java)) {
                BaseCategory(entity as Employee)
            } else {
                objectMapper.convertValue(entity, BaseCategory::class.java)
            }
        }

        return list
    }

    fun findById(id: UUID): T {
        if (!validateFindById(id)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        return repository.findById(id)
            .orElseThrow { CategoryNotFoundException("notFound", "$categoryType không tìm thấy với id $id") }
    }

    fun findByCode(code: String): BaseCategory? {
        if (!validateFindByCode(code)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        return repository.findByCode(categoryType.categoryClass, code, { entity ->
            if (Employee::class.java.isAssignableFrom(categoryType.categoryClass.java)) {
                BaseCategory(entity as Employee)
            } else {
                objectMapper.convertValue(entity, BaseCategory::class.java)
            }
        })
    }

    fun create(entity: T): T {
        beforeAudit(entity)
        if (!validateCreate(entity)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        val saved = repository.save(entity)
        afterAudit(saved)
        return saved
    }

    fun create(
        category: CategoryType,
        entityDTO: Map<String, Any>,
    ): ICategory {
        val entity: T = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as T
        return create(entity)
    }

    fun update(id: UUID, entity: T): T {
        beforeAudit(entity)
        findById(id)
        if (!validateUpdate(id, entity)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        val saved = repository.save(entity.apply { this.id = id })
        afterAudit(saved)
        return saved
    }

    fun update(
        category: CategoryType,
        id: UUID,
        entityDTO: Map<String, Any>,
    ): ICategory {
        val entity = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as T
        return update(id, entity)
    }

    fun deleteById(id: UUID): UUID {
        if (!validateDelete(id)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        findById(id).run {
            if (this is ICategoryCanDelete) {
                isDeleted = true
                val saved = repository.save(this)
                afterAudit(saved)
                saved
            } else throw NotImplementedError("can not delete this entity")
        }
        return id
    }

    fun beforeAudit(entity: T) {}
    fun afterAudit(entity: T) {}

    fun export(
        response: HttpServletResponse,
        searchModel: SearchModel,
        fileName: String = "${categoryType.name.lowercase()}.xlsx",
        pageSize: Int = MAX_PAGE_SIZE_EXPORT
    ) {

        val firstPage = EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MAX_PAGE_SIZE_EXPORT
        ) { page, size ->
            repository.searchCommon(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(response, fileName)

        exportStreamingByPage(
            outputStream = response.outputStream,
            pageFetcher = { page, size ->
                if (page == 0) firstPage
                else repository.searchCommon(
                    searchModel,
                    PageRequest.of(page, size)
                )
            },
            pageSize = pageSize
        )
    }

    fun exportStreamingByPage(
        outputStream: OutputStream,
        pageFetcher: (Int, Int) -> Page<out Any>,
        pageSize: Int
    ) {
        throw UnsupportedOperationException(
            "Export by page not supported for $categoryType"
        )
    }

    fun exportJdbcStreamingCommon(
        searchModel: SearchModel,
        response: HttpServletResponse
    ) {
        val exportService = createExportService()

        exportService.exportJdbcStreamingCommon(searchModel, response)
    }

    protected fun createExportService(): BaseExportService<SearchModel, *> {
        throw UnsupportedOperationException("Export not supported for $categoryType")
    }

//    fun activeById(id: UUID) {
//        findById(id).run {
//            isActive = true
//            repository.save(this)
//        }
//    }
//
//    fun deActiveById(id: UUID) {
//        findById(id).run {
//            isActive = false
//            repository.save(this)
//        }
//    }
}
