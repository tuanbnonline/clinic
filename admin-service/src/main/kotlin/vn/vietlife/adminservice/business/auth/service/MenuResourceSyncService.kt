package vn.vietlife.adminservice.business.auth.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.repository.ResourceRepository
import vn.vietlife.adminservice.business.category.entity.Menu
import vn.vietlife.adminservice.business.category.repository.MenuRepository

/**
 * Service để đồng bộ Resource cho Menu
 * Tự động tạo Resource cho các Menu chưa có resourceId
 */
@Service
class MenuResourceSyncService(
    private val menuRepository: MenuRepository,
    private val resourceService: ResourceService,
    private val resourceRepository: ResourceRepository,
    @Value("\${spring.application.name}") private val serviceName: String
) {

    /**
     * Đồng bộ Resource cho tất cả Menu chưa có resourceId
     * Tự động tạo Resource dựa trên code và name của Menu
     */
    @Transactional
    fun syncResourcesForMenus() {
        println("[MenuResourceSyncService] Bắt đầu đồng bộ Resource cho Menu...")
        
        val menusWithoutResource = menuRepository.findByIsActiveTrueAndIsDeletedFalse()
            .filter { it.resourceId == null }
        
        println("[MenuResourceSyncService] Tìm thấy ${menusWithoutResource.size} menu chưa có resource")
        
        menusWithoutResource.forEach { menu ->
            try {
                syncResourceForMenu(menu)
            } catch (e: Exception) {
                println("[MenuResourceSyncService] Lỗi khi đồng bộ resource cho menu ${menu.code}: ${e.message}")
                e.printStackTrace()
            }
        }
        
        println("[MenuResourceSyncService] Hoàn thành đồng bộ Resource cho Menu")
    }

    /**
     * Đồng bộ Resource cho một Menu cụ thể
     * Sử dụng mapping từ MenuResourceMapping để map với Resource code từ @ResourceDef
     */
    @Transactional
    fun syncResourceForMenu(menu: Menu) {
        if (menu.resourceId != null) {
            println("[MenuResourceSyncService] Menu ${menu.code} đã có resourceId=${menu.resourceId}, bỏ qua")
            return
        }

        if (menu.code == null) {
            println("[MenuResourceSyncService] Menu không có code, không thể tạo resource")
            return
        }

        // Lấy resource code từ mapping (dựa trên Component -> API Service -> Entity -> @ResourceDef)
        val resourceCode = ComponentEntityAnalyzer.getResourceCodeFromComponentKey(menu.code!!)
        
        if (resourceCode == null) {
            println("[MenuResourceSyncService] ⚠️ Không tìm thấy mapping cho menu code=${menu.code}. " +
                    "Menu này có thể không cần resource hoặc cần bổ sung mapping trong ComponentEntityAnalyzer. " +
                    "Mapping được xác định từ: Component -> API Service -> Entity -> @ResourceDef")
            return
        }

        // Tìm resource theo code (đã được đăng ký từ @ResourceDef bởi ResourceRegistryService)
        // ResourceRegistryService sẽ tự động tạo resource từ @ResourceDef khi khởi động
        val existingResource = resourceRepository.findByCode(resourceCode)
        
        if (existingResource == null) {
            println("[MenuResourceSyncService] ⚠️ Resource với code=$resourceCode chưa được đăng ký từ @ResourceDef. " +
                    "Vui lòng đảm bảo entity có annotation @ResourceDef và ResourceRegistryService đã chạy.")
            return
        }

        // Cập nhật menu với resourceId
        if (existingResource.id != null && menu.id != null) {
            menu.resourceId = existingResource.id
            menuRepository.save(menu)
            println("[MenuResourceSyncService] ✅ Đã cập nhật menu ${menu.code} với resourceId=${existingResource.id} (resource code: $resourceCode)")
        }
    }

    /**
     * Đồng bộ Resource cho một menu cụ thể theo code
     */
    @Transactional
    fun syncResourceForMenuByCode(menuCode: String) {
        val menu = menuRepository.findByIsActiveTrueAndIsDeletedFalse()
            .firstOrNull { it.code == menuCode }
        
        if (menu == null) {
            println("[MenuResourceSyncService] Không tìm thấy menu với code=$menuCode")
            return
        }
        
        syncResourceForMenu(menu)
    }
}

