//package vn.vietlife.adminservice.business.category.service
//
//import jakarta.annotation.PostConstruct
//import org.springframework.stereotype.Service
//import vn.vietlife.adminservice.business.category.entity.GroupCategoryCode
//import vn.vietlife.adminservice.business.category.entity.GroupCategoryCode.Companion.defaultGroupCodes
//import vn.vietlife.adminservice.business.category.repository.GroupCategoryCodeRepository
//
////Su dung cac group category code mac dinh cua he thong
//// Vi du lay danh muc gioi tinh de luu thong tin user thi tim trong bang Category voi groupCode = "GENDER"
//@Service
//class GroupCategoryCodeService(
//    private val groupCategoryCodeRepository: GroupCategoryCodeRepository,
//) {
//    @PostConstruct
//    fun initData() {
//        val existingCodes = groupCategoryCodeRepository.findAll()
//            .associateBy { it.code }
//        defaultGroupCodes.forEach {
//            if (existingCodes[it] == null) {
//                groupCategoryCodeRepository.save(GroupCategoryCode(code = it))
//            }
//        }
//    }
//
//    fun getAll(): MutableList<GroupCategoryCode> {
//        return groupCategoryCodeRepository.findAll()
//    }
//
//    fun findByCode(code: String, isDeleted: Boolean = true): GroupCategoryCode? {
//        return groupCategoryCodeRepository.findFirstByCode(code)
//    }
//
//}