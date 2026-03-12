package vn.vietlife.core.config

/**
 * Enum định nghĩa các Action trong hệ thống permission
 * 
 * Được rà soát từ các API thực tế trong hệ thống HIS:
 * - admin-service, outpatient-service, pharma-service, payment-service, paraclinical-service
 * 
 * Phân loại:
 * - CRUD cơ bản: VIEW, ADD, EDIT, DELETE
 * - Quản lý: CONFIG, EXPORT, IMPORT, PRINT, SYNC
 * - Workflow: APPROVE, REJECT, CONFIRM, CANCEL, FINISH, EXECUTE, RELEASE
 * - Business operations: DISPENSE, DECLINE, PAY, PUBLISH, RETURN
 * - Data management: RESTORE, DUPLICATE, REVERT, ARCHIVE
 * 
 * Lưu ý phân biệt:
 * - REJECT vs CANCEL: REJECT = từ chối (có lý do, có thể phê duyệt lại), CANCEL = hủy bỏ (không thể phục hồi)
 * - RELEASE vs CONFIRM: RELEASE = phát hành ra ngoài (cho khách hàng), CONFIRM = xác nhận nội bộ
 * - EXECUTE vs FINISH: EXECUTE = bắt đầu thực hiện, FINISH = hoàn thành
 * - DECLINE vs REJECT: DECLINE = từ chối đơn thuốc (pharma-specific), REJECT = từ chối chung
 * - PUBLISH vs RELEASE: PUBLISH = phát hành hóa đơn/invoice, RELEASE = phát hành kết quả
 */
enum class Action {
    // ========== CRUD CƠ BẢN ==========
    /** Xem dữ liệu */
    VIEW,
    /** Thêm mới */
    ADD,
    /** Chỉnh sửa */
    EDIT,
    /** Xóa */
    DELETE,
    
    // ========== QUẢN LÝ ==========
    /** Cấu hình */
    CONFIG,
    /** Xuất dữ liệu */
    EXPORT,
    /** Nhập dữ liệu */
    IMPORT,
    /** In ấn */
    PRINT,
    /** Đồng bộ dữ liệu */
    SYNC,
    /** Áp dụng */
    APPLY,

    // ========== WORKFLOW ==========
    /** Phê duyệt */
    APPROVE,
    /** Từ chối (có lý do, có thể phê duyệt lại) */
    REJECT,
    /** Xác nhận (nội bộ) */
    CONFIRM,
    /** Hủy bỏ (không thể phục hồi) */
    CANCEL,
    /** Hoàn thành */
    FINISH,
    /** Thực hiện (bắt đầu thực hiện) */
    EXECUTE,
    /** Phát hành kết quả (ra ngoài) */
    RELEASE,
    /** Hủy bỏ xác nhận */
    CANCEL_CONFIRMATION,
    /** Mở lại */
    RE_OPEN,
    
    // ========== BUSINESS OPERATIONS ==========
    /** Xuất thuốc (pharma-specific) */
    DISPENSE,
    /** Từ chối đơn thuốc (pharma-specific, khác REJECT) */
    DECLINE,
    /** Thanh toán */
    PAY,
    /** Phát hành hóa đơn/invoice */
    PUBLISH,
    /** Hoàn trả */
    RETURN,
    
    // ========== QUẢN LÝ DỮ LIỆU ==========
    /** Khôi phục dữ liệu đã xóa */
    RESTORE,
    /** Sao chép/Clone */
    DUPLICATE,
    /** Hoàn nguyên về trạng thái trước */
    REVERT,
    /** Lưu trữ */
    ARCHIVE,

    /** Chuyển chuyên khoa */
    TRANSFER_EXAM
}

enum class DataSource {
    CACHE, DATABASE
}


//CLASS -> default strict =true
//Method -> default =false
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Permission(
    vararg val actions: Action,
    val dataSource: DataSource = DataSource.CACHE,
    /**
     * - strict = false (default): user được phép nếu có TẤT CẢ `actions` (userActions ⊇ requiredActions)
     * - strict = true: user chỉ được phép nếu action trên menu khớp CHÍNH XÁC (userActions == requiredActions)
     *
     * Lưu ý: strict=true thường chỉ dùng cho các case đặc thù; đa số endpoint nên để default.
     */
    val strict: Boolean = false
)