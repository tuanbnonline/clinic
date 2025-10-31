package vn.vietlife.log_util

import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.ApplicationContext
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import org.springframework.util.DigestUtils
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping


@Component
class ControllerScanner(
    private val handlerMapping: RequestMappingHandlerMapping,
    private val logActionConfigRepository: LogActionConfigRepository,
    private val applicationContext: ApplicationContext,
    @Value("\${spring.application.name}") val serviceName: String
) {
    @EventListener(ApplicationReadyEvent::class)
    @Transactional
    fun onAppReady() {

//        val controllers = applicationContext.getBeansWithAnnotation(RestController::class.java)
//        val scannedMethods: MutableSet<String?> = HashSet()
//
//        for (controller in controllers.values) {
//            val clazz: Class<*> = controller.javaClass
//            val controllerName = clazz.getSimpleName()
//
//            for (method in clazz.getDeclaredMethods()) {
//                if (method.isAnnotationPresent(RequestMapping::class.java) ||
//                    method.isAnnotationPresent(GetMapping::class.java) ||
//                    method.isAnnotationPresent(PostMapping::class.java) ||
//                    method.isAnnotationPresent(PutMapping::class.java) ||
//                    method.isAnnotationPresent(DeleteMapping::class.java)
//                ) {
//                    val methodName = method.getName()
//                    scannedMethods.add(controllerName + "#" + methodName)
//                }
//            }
//        }


        val logActionConfigMap = mutableMapOf<String, LogActionConfig>()
        handlerMapping.handlerMethods.forEach { (mappingInfo, handlerMethod) ->
            val controller = handlerMethod.beanType.simpleName
            val methodName = handlerMethod.method.name
            val methodGenericString = handlerMethod.method.toGenericString()
            val path = mappingInfo.pathPatternsCondition?.patterns?.joinToString(",")
            val httpMethod = mappingInfo.methodsCondition.methods.joinToString(",")
            val mappingKey = "${httpMethod}#${path}#${methodGenericString}"

            val md5Hash: String = DigestUtils.md5DigestAsHex(mappingKey.toByteArray())

            logActionConfigMap[md5Hash] = LogActionConfig().apply {
                id = md5Hash
                this@apply.serviceName = this@ControllerScanner.serviceName
                mvcTierName = controller
                this.methodName = methodName
                this.methodGenericString = methodGenericString
                this.path = path
                this.httpMethod = httpMethod
            }
        }
        val ids = logActionConfigRepository.findAllIdByServiceName(serviceName)
        //Method trong new version.
        val newIds = logActionConfigMap.keys - ids
        val newLogActionConfigs = newIds.map { logActionConfigMap[it] }
        logActionConfigRepository.saveAll(newLogActionConfigs)

        //Method old version inactive
        val inActiveIds = ids - logActionConfigMap.keys
        logActionConfigRepository.deactivateByIdIn(inActiveIds)
    }
}