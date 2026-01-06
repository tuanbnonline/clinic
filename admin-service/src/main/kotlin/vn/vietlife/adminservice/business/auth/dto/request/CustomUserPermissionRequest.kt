package vn.vietlife.adminservice.business.auth.dto.request

import java.util.*

/**
 * Request để tạo/cập nhật custom permissions cho user
 * Custom permissions sẽ ghi đè (override) default permissions từ role
 */
data class CustomUserPermissionRequest(
    /**
     * User ID cần gán quyền
     */
    val userId: UUID,
    
    /**
     * Role ID (để đảm bảo permission thuộc về role nào)
     */
    val roleId: UUID,
    
    /**
     * Menu ID
     */
    val menuId: UUID,
    
    /**
     * Danh sách action codes (VD: ["VIEW", "EDIT", "DELETE"])
     * Nếu empty list → xóa tất cả custom permissions cho menu này
     */
    val actionCodes: List<String>,
    
    /**
     * isActive: true = grant permission, false = deny permission
     * Mặc định true
     */
    val isActive: Boolean = true
)

