package vn.vietlife.adminservice.business.auth.service

import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service

@Service
class InitService(
    private val userRoleMenuActionService: UserRoleMenuActionService
) {
    @PostConstruct
    fun syncUserRoleMenuActions() {
        userRoleMenuActionService.syncUserRoleMenuActions()
    }
}