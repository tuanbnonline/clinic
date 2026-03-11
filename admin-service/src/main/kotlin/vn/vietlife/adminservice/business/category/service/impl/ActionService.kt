package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.ActionNotFoundException
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.ActionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*
import vn.vietlife.core.config.Action as ActionEnum

@Service
class ActionService(
    override val repository: ActionRepository, objectMapper: ObjectMapper
) : ACategoryService<Action>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.ACTION

    override fun validateCreate(entity: Action): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã danh mục bị trùng")
        }
        return true
    }

    fun getAllActions() = repository.findAllByIsDeleted(false)

    @Transactional
    fun syncActions(actions: List<Action>): List<Action> {
        val savedActions = repository.findAll().associateBy { it.code }
        val actionsToSave = mutableListOf<Action>()

        val actionCodes = actions.mapNotNull { it.code }.toSet()

        actions.forEach { action ->
            val savedAction = savedActions[action.code]

            if (savedAction == null) {
                actionsToSave.add(
                    Action(
                        code = action.code!!,
                        name = action.name,
                        isActive = true,
                        isDeleted = false
                    )
                )
            } else {
                var hasUpdated = false

                if (savedAction.name != action.name) {
                    savedAction.name = action.name
                    hasUpdated = true
                }
                if (savedAction.isActive != true) {
                    savedAction.isActive = true
                    hasUpdated = true
                }
                if (savedAction.isDeleted == true) {
                    savedAction.isDeleted = false
                    hasUpdated = true
                }

                if (hasUpdated) {
                    actionsToSave.add(savedAction)
                }
            }
        }

        savedActions.values
            .filter { it.code !in actionCodes && it.isActive == true }
            .forEach { action ->
                action.isActive = false
                actionsToSave.add(action)
            }

        if (actionsToSave.isNotEmpty()) {
            return repository.saveAll(actionsToSave)
        }
        return listOf()
    }

    fun getById(actionId: UUID): Action = repository.findById(actionId)
        .orElseThrow { ActionNotFoundException("actionNotFound", "Hành động $actionId không tìm thấy") }

    /**
     * Sync actions từ enum Action (BE) vào DB
     * BE enum là source of truth cho actions
     * @return Số lượng actions đã được sync
     */
    @Transactional
    fun syncActionsFromEnum(): List<Action> {
        println("[ActionService] syncActionsFromEnum: Starting sync from Action enum...")

        val enumActions = ActionEnum.entries.map { actionEnum ->
            Action(
                code = actionEnum.name,
                name = getActionName(actionEnum),
                isActive = true,
                isDeleted = false
            )
        }

        println("[ActionService] syncActionsFromEnum: Found ${enumActions.size} actions in enum")
        val savedActions = syncActions(enumActions)
        println("[ActionService] syncActionsFromEnum: Sync completed")

        return savedActions
    }

    /**
     * Map enum Action → Vietnamese name
     * Dựa vào comment trong enum Action
     */
    private fun getActionName(action: ActionEnum): String {
        return when (action) {
            // ========== CRUD CƠ BẢN ==========
            ActionEnum.VIEW -> "Xem"
            ActionEnum.ADD -> "Thêm mới"
            ActionEnum.EDIT -> "Chỉnh sửa"
            ActionEnum.DELETE -> "Xóa"

            // ========== QUẢN LÝ ==========
            ActionEnum.CONFIG -> "Cấu hình"
            ActionEnum.EXPORT -> "Xuất dữ liệu"
            ActionEnum.IMPORT -> "Nhập dữ liệu"
            ActionEnum.PRINT -> "In phiếu"
            ActionEnum.SYNC -> "Đồng bộ dữ liệu"
            ActionEnum.APPLY -> "Áp dụng"

            // ========== WORKFLOW ==========
            ActionEnum.APPROVE -> "Phê duyệt"
            ActionEnum.REJECT -> "Từ chối"
            ActionEnum.CONFIRM -> "Xác nhận"
            ActionEnum.CANCEL -> "Hủy bỏ"
            ActionEnum.FINISH -> "Hoàn thành"
            ActionEnum.EXECUTE -> "Thực hiện"
            ActionEnum.RELEASE -> "Phát hành"
            ActionEnum.CANCEL_CONFIRMATION -> "Hủy xác nhận"
            ActionEnum.RE_OPEN -> "Mở lại"

            // ========== BUSINESS OPERATIONS ==========
            ActionEnum.DISPENSE -> "Xuất thuốc"
            ActionEnum.DECLINE -> "Từ chối đơn thuốc"
            ActionEnum.PAY -> "Thanh toán"
            ActionEnum.PUBLISH -> "Phát hành hóa đơn"
            ActionEnum.RETURN -> "Hoàn trả"

            // ========== QUẢN LÝ DỮ LIỆU ==========
            ActionEnum.RESTORE -> "Khôi phục"
            ActionEnum.DUPLICATE -> "Sao chép"
            ActionEnum.REVERT -> "Hoàn nguyên"
            ActionEnum.ARCHIVE -> "Lưu trữ"

            ActionEnum.TRANSFER_EXAM -> "Chuyển chuyên khoa"
        }
    }
}
