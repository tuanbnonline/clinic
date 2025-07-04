//package vn.vietlife.adminservice.business.category.repository
//
//import org.springframework.data.domain.Page
//import org.springframework.data.domain.Pageable
//import org.springframework.data.jpa.repository.Query
//import org.springframework.stereotype.Repository
//import vn.vietlife.adminservice.business.category.dto.SearchModel
//import vn.vietlife.adminservice.business.category.dto.response.UserDTO
//import vn.vietlife.adminservice.business.category.entity.User
//
//@Repository
//interface UserRepository : ICategoryHasCodeRepository<User> {
//
//    @Query(
//        """
//        select new vn.vietlife.adminservice.business.category.dto.response.UserDTO(
//            u,d.name
//        )
//        from User u
//            left join Department d on u.deptId = d.id and d.isDeleted = false and d.isActive = true
//        where (coalesce(:#{#searchModel.name},null) is null or lower(u.name) like concat('%',lower(:#{#searchModel.name}),'%'))
//        and (coalesce(:#{#searchModel.code},null) is null or lower(u.code) like concat('%',lower(:#{#searchModel.code}),'%'))
//        and u.isDeleted = false
//    """
//    )
//    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<UserDTO>
//}