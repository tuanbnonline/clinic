package vn.vietlife.sercurity.resource

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class ResourceRegistryRunner(
    private val registryService: ResourceRegistryService
) {
    @EventListener(ApplicationReadyEvent::class)
    fun onReady() {
        registryService.registerResources()
    }
}
