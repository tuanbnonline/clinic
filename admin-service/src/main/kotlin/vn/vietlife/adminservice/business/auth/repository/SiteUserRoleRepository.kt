package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.auth.entity.SiteUserRole
import java.util.*


interface SiteUserRoleRepository : JpaRepository<SiteUserRole, UUID> {

}