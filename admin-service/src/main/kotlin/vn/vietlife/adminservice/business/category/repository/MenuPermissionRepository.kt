package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.MenuPermission
import java.util.*


interface MenuPermissionRepository : JpaRepository<MenuPermission, UUID> {

}