package vn.vietlife.utils.log

import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.core.appender.RollingFileAppender
import org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy
import org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy
import org.apache.logging.log4j.core.config.LoggerConfig
import org.apache.logging.log4j.core.layout.PatternLayout
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component


@Component
class DynamicLog4j2Service(
//    @param:Value("\${logging.file.path:logs}") private val logDir: String,
//    @param:Value("\${logging.pattern.file}") private val pattern: String,
//    @param:Value("\${logging.log4j2.appender.rolling.filePattern}") private val filePattern: String,
//    @param:Value("\${logging.log4j2.appender.rolling.policies.size.size}") private val maxSize: String,
//    @param:Value("\${logging.log4j2.appender.rolling.strategy.max}") private val maxFiles: String
) {

    fun enableFileLoggingForClass(targetClass: Class<*>, filePath: String) {
        val context = LogManager.getContext(false) as LoggerContext
        val config = context.configuration

        // Layout định dạng log
        val layout = PatternLayout.newBuilder()
            .withPattern("%d{yyyy-MM-dd HH:mm:ss} %-5level [%t] %c{1} - %msg%n")
            .withConfiguration(config)
            .build()

        // Chính sách rolling theo dung lượng
        val sizePolicy = SizeBasedTriggeringPolicy.createPolicy("10MB")

        // Chiến lược rollover
        val strategy = DefaultRolloverStrategy.newBuilder()
            .withMax("7")
            .withConfig(config)
            .build()

        // Appender mới
        val appender = RollingFileAppender.newBuilder()
            .setName("${targetClass.simpleName}Appender")
            .withFileName(filePath)
            .withFilePattern("$filePath.%d{yyyy-MM-dd}.%i.gz")
            .setLayout(layout)
            .withPolicy(sizePolicy)
            .withStrategy(strategy)
            .setConfiguration(config)
            .build()

        appender.start()

        // Tạo LoggerConfig riêng cho class
        val loggerName = targetClass.name
        val loggerConfig = LoggerConfig(loggerName, org.apache.logging.log4j.Level.DEBUG, false)
        loggerConfig.addAppender(appender, org.apache.logging.log4j.Level.DEBUG, null)

        config.addLogger(loggerName, loggerConfig)
        context.updateLoggers()
    }


}