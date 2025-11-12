package vn.vietlife.log_util

import jakarta.transaction.Transactional
import org.redisson.api.RSet
import org.redisson.api.RedissonClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.ApplicationContext
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import org.springframework.util.DigestUtils
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping


@Component
class MvcTierScanner(
    private val handlerMapping: RequestMappingHandlerMapping,
    private val redissonClient: RedissonClient,
    private val logActionConfigRepository: LogActionConfigRepository,
    private val applicationContext: ApplicationContext,
    @param:Value("\${spring.application.name}") val serviceName: String
) {
    @EventListener(ApplicationReadyEvent::class)
    @Transactional
//    @Async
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
        val controllerSet = mutableSetOf<String>()
        handlerMapping.handlerMethods.forEach { (mappingInfo, handlerMethod) ->
            val controller = handlerMethod.beanType.name
            controllerSet.add(handlerMethod.beanType.name)
            val methodName = handlerMethod.method.name
            val methodGenericString = handlerMethod.method.toGenericString()
            val path = mappingInfo.pathPatternsCondition?.patterns?.joinToString(",")
            val httpMethod = mappingInfo.methodsCondition.methods.joinToString(",")

            val md5Hash: String = DigestUtils.md5DigestAsHex(methodGenericString.toByteArray())

            logActionConfigMap[md5Hash] = LogActionConfig().apply {
                methodHash = md5Hash
                this@apply.serviceName = this@MvcTierScanner.serviceName
                mvcTierName = controller
                this.methodName = methodName
                this.methodGenericString = methodGenericString
                this.path = path
                this.httpMethod = httpMethod
            }
        }
        controllerSet.forEach { controller ->
            val md5Hash: String = DigestUtils.md5DigestAsHex(controller.toByteArray())
            logActionConfigMap[md5Hash] = LogActionConfig().apply {
                methodHash = md5Hash
                this@apply.serviceName = this@MvcTierScanner.serviceName
                mvcTierName = controller
            }
        }

        val methodHashes = logActionConfigRepository.findAllMethodHashByServiceName(serviceName)
        //Method trong new version.
        val newIds = logActionConfigMap.keys - methodHashes
        val newLogActionConfigs = newIds.map { logActionConfigMap[it] }
        logActionConfigRepository.saveAll(newLogActionConfigs)

        //Method old version inactive
        val inActiveMethodHashes = methodHashes - logActionConfigMap.keys
        logActionConfigRepository.deactivateByIdIn(inActiveMethodHashes)

        //Lưu cache những method trace
        val traceMethodHashes = logActionConfigRepository.findAllMethodHashByIsTrace(true)

//        Key chưa tồn tại → Redis chưa có gì.
//        Gọi addAll(traceIds) → Redisson gửi lệnh SADD someKey value1 value2 ... đến Redis.
//        Redis tự tạo key someKey và thêm các phần tử.
//        Lưu ý:
//        Nếu bạn chỉ gọi getSet() mà không gọi add / addAll / remove / readAll, key không được tạo, Redis vẫn trống.
//        Đây là hành vi chuẩn, giúp không tạo key rác nếu bạn chỉ muốn reference proxy mà không thay đổi dữ liệu.
        val traceSet: RSet<String> =
            redissonClient.getSet(LOG_ACTION_CONFIG_SERVICE_NAME_KEY_FORMAT.format(serviceName))
//        Gọi xóa tất cả phần tử bên trong Set, nhưng key vẫn tồn tại.
        traceSet.clear()
        traceSet.addAll(traceMethodHashes)
    }
}