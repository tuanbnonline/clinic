//package vn.vietlife.utils.log
//
//import org.apache.logging.log4j.LogManager
//import org.apache.logging.log4j.core.LoggerContext
//import org.apache.logging.log4j.core.appender.RollingFileAppender
//import org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy
//import org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy
//import org.apache.logging.log4j.core.config.LoggerConfig
//import org.apache.logging.log4j.core.layout.PatternLayout
//import org.springframework.beans.factory.annotation.Value
//import org.springframework.stereotype.Component
//
//
//@Component
//class DynamicLog4j2Service(
//    @param:Value("\${logging.file.path:logs}") private val logDir: String,
//    @param:Value("\${logging.log4j2.appender.rolling.filePattern}") private val filePattern: String,
//    @param:Value("\${logging.log4j2.appender.rolling.policies.time.interval}") private val interval: Int,
//    @param:Value("\${logging.log4j2.appender.rolling.policies.time.modulate}") private val modulate: Boolean,
//    @param:Value("\${logging.log4j2.appender.rolling.policies.size.size}") private val maxFileSize: String,
//    @param:Value("\${logging.log4j2.appender.rolling.strategy.max}") private val maxFiles: String
//) {
//
//    fun enableFileLoggingForClass(targetClass: Class<*>) {
//        val context = LogManager.getContext(false) as LoggerContext
//        val config = context.configuration
//
//        // Layout định dạng log
//        val layout = PatternLayout.newBuilder()
//            .withPattern(filePattern)
//            .withConfiguration(config)
//            .build()
//
//        // Chính sách rolling theo dung lượng
//        val sizePolicy = SizeBasedTriggeringPolicy.createPolicy(maxFileSize)
//
//        // Chiến lược rollover
//        val strategy = DefaultRolloverStrategy.newBuilder()
//            .withMax(maxFiles)
//            .withConfig(config)
//            .build()
//
//        // Appender mới
//        val filePath = "${targetClass.simpleName}.log"
//        val appender = RollingFileAppender.newBuilder()
//            .setName("${targetClass.simpleName}Appender")
//            .withFileName(filePath)
//            .withFilePattern("$filePath.%d{yyyy-MM-dd}.%i")
//            .setLayout(layout)
//            .withPolicy(sizePolicy)
//            .withStrategy(strategy)
//            .setConfiguration(config)
//            .build()
//
//        appender.start()
//
//        // Tạo LoggerConfig riêng cho class
//        val loggerName = targetClass.name
//        val loggerConfig = LoggerConfig(loggerName, org.apache.logging.log4j.Level.DEBUG, false)
//        loggerConfig.addAppender(appender, org.apache.logging.log4j.Level.DEBUG, null)
//
//        config.addLogger(loggerName, loggerConfig)
//        context.updateLoggers()
//    }
//
//
//}