//package vn.vietlife.adminservice.business.category.entity
//
//import jakarta.persistence.*
//
////Dac biet luu nhung group code cua he thong, khong duoc xoa sua
//@Entity
//@Table(name = "sys_group_category_code")
//class GroupCategoryCode(
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    val id: Long? = null,
//    val code: String,
//    val description: String? = null
//) {
//    companion object {
//         val defaultGroupCodes = listOf(
//            "GENDER", "POSITION", "EDU_LEVEL", "HR_GROUP",
//            "HR_STATUS", "SPECIALITY", "FACILITY_SPECIALITY",
//            "FACILITY_TYPE", "FACILITY_GROUP", "AREA_REGION",
//            "ORG_ADMINISTRATIVE", "HT"
//        )
//    }
//}