package vn.vietlife.utils.abac

import vn.vietlife.core.config.Action
import kotlin.reflect.KClass

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class AbacCheck(
    val resource: KClass<*>,
    val action: Action,

    /**
     * Đường dẫn lấy ID resource từ method args
     * Ví dụ:
     *  - "id"
     *  - "dto.id"
     *  - "dto.data.id"
     *
     * Rỗng = không cần ID (ADD, LIST)
     */
    val idPath: String = ""
)
