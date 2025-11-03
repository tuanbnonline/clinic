//package vn.vietlife.utils.log
//
//import org.springframework.web.bind.annotation.PostMapping
//import org.springframework.web.bind.annotation.RequestMapping
//import org.springframework.web.bind.annotation.RequestParam
//import org.springframework.web.bind.annotation.RestController
//
//
//@RestController
//
//@RequestMapping("/log4j2")
//
//class DynamicLog4j2Controller(private val dynamicLog4j2Service: DynamicLog4j2Service) {
//
////    @PostMapping("/enable-file-log")
////    fun enableFileLog(@RequestParam className: String, @RequestParam filePath: String?): String {
////        try {
////            val targetClass = Class.forName(className)
////            dynamicLog4j2Service.enableFileLoggingForClass(targetClass, filePath)
////            return "File logging enabled for " + className + " at: " + filePath
////        } catch (e: ClassNotFoundException) {
////            return "Class not found: " + className
////        }
////    }
//
////    @GetMapping("/test")
////    fun testLog(): String {
////        val logger: Logger = LogManager.getLogger(Log4j2Controller::class.java)
////        logger.info("This is a test log for dynamic file logging with Log4j2!")
////        return "Check your log file!"
////    }
//
//}