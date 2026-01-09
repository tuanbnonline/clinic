package vn.vietlife.adminservice.business.auth.service

import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.service.impl.ActionService
import vn.vietlife.sercurity.resource.ResourceRegistryService

@Service
class InitService(
    private val resourceRegistryService: ResourceRegistryService,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    private val actionService: ActionService,
//    private val menuResourceSyncService: MenuResourceSyncService
) {
    @PostConstruct
    fun init() {
        // Bước 0: Đồng bộ Actions từ enum Action (BE) vào DB
        // BE enum là source of truth cho actions
        actionService.syncActionsFromEnum()
        
        // Bước 1: Đăng ký Resource từ @ResourceDef (quét tất cả entity có @ResourceDef và tạo Resource trong DB)
        resourceRegistryService.registerResources()
        
        // Bước 2: Đồng bộ Resource cho Menu (map menu code -> resource code -> gán resourceId cho menu)
//        menuResourceSyncService.syncResourcesForMenus()
        
        // Bước 3: Đồng bộ UserRoleMenuActions (tính toán permissions từ Role và User)
        userRoleMenuActionService.syncUserRoleMenuActions()
    }
}