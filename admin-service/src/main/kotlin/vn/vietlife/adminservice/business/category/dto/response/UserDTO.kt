//package vn.vietlife.adminservice.business.category.dto.response
//
//import vn.vietlife.adminservice.business.category.entity.User
//import java.io.Serializable
//import java.time.LocalDateTime
//
///**
// * DTO for {@link vn.vietlife.adminservice.business.category.entity.User}
// */
//data class UserDTO(
//    var createdAt: LocalDateTime? = null,
//    var createdBy: String? = null,
//    var lastUpdatedAt: LocalDateTime? = null,
//    var lastUpdateBy: String? = null,
//    var id: Long? = null,
//    var code: String? = null,
//    var name: String? = null,
//    var description: String? = null,
//    var isActive: Boolean? = true,
//    var isDeleted: Boolean? = false,
//    var orderNum: Int? = 0,
//    var username: String? = null,
//    var fullName: String? = null,
//    var password: String? = null,
//    var email: String? = null,
//    var phone: String? = null,
//    var type: String? = null,
//    var deptId: Long? = null,
//    var deptName: String? = null
//) : Serializable {
//    constructor(c: User, deptName: String?) : this(
//        createdAt = c.createdAt,
//        createdBy = c.createdBy,
//        lastUpdatedAt = c.lastUpdatedAt,
//        lastUpdateBy = c.lastUpdatedBy,
//        id = c.id,
//        code = c.code,
//        name = c.name,
//        description = c.description,
//        isActive = c.isActive,
//        isDeleted = c.isDeleted,
//        orderNum = c.orderNum,
//        username = c.username,
//        fullName = c.fullName,
//        password = c.password,
//        email = c.email,
//        phone = c.phone,
//        type = c.type,
//        deptId = c.deptId,
//        deptName = deptName,
//    )
//}