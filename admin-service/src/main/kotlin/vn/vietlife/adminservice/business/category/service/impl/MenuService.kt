package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.service.UserRoleMenuActionService
import vn.vietlife.adminservice.business.category.dto.response.MenuDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Menu
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.MenuRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.user.UserType
import java.util.*

@Service
class MenuService(
    override val repository: MenuRepository,
    private val userService: UserService,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    objectMapper: ObjectMapper
) : ACategoryService<Menu>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.MENU

    override fun validateCreate(entity: Menu): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã danh mục bị trùng")
        }
        return true
    }

    override fun create(entity: Menu): Menu {
        if (!validateCreate(entity)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")

        if (entity.parentId != null) {
            val parentMenu = findById(entity.parentId)
            entity.treePath = parentMenu.treePath + "/" + entity.path
        } else {
            entity.treePath = entity.path
        }

        val saved = repository.save(entity)
        userRoleMenuActionService.syncUserRoleMenuActions()
        return saved
    }

    override fun update(id: UUID, entity: Menu): Menu {
        findById(id)
        if (!validateUpdate(id, entity)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")

        if (entity.parentId != null) {
            val parentMenu = findById(entity.parentId)
            entity.treePath = parentMenu.treePath + "/" + entity.path
        } else {
            entity.treePath = entity.path
        }
        val saved = repository.save(entity.apply { this.id = id })
        userRoleMenuActionService.syncUserRoleMenuActions()
        return saved
    }

    fun getAllActive() = repository.findAllActive()

    fun getUserMenus(siteId: UUID, userId: UUID): List<MenuDTO> {
        val user = userService.getById(userId)
        if (user.userType == UserType.SYSTEM_ADMIN) {
            return repository.findAdminMenus()
        }

        return repository.findUserMenus(userId, siteId)
    }
}
