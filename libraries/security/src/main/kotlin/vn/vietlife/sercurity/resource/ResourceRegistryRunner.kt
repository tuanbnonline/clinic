package vn.vietlife.sercurity.resource

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class ResourceRegistryRunner(
    private val registryService: ResourceRegistryService
) {
    @PersistenceContext
    lateinit var entityManager: EntityManager

    @EventListener(ApplicationReadyEvent::class)
    fun onReady() {
        registryService.registerResources()
    }
}
