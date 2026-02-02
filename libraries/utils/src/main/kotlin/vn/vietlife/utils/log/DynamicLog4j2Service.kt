package vn.vietlife.utils.log

import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.core.appender.RollingFileAppender
import org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy
import org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy
import org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy
import org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy
import org.apache.logging.log4j.core.config.LoggerConfig
import org.apache.logging.log4j.core.layout.PatternLayout
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import vn.vietlife.utils.exception.NotFoundException


@Component
class DynamicLog4j2Service(
    @param:Value("\${logging.servicePath}") private val servicePath: String,
    @param:Value("\${logging.filePatternSuffix}") private val filePatternSuffix: String,
    @param:Value("\${logging.pattern}") private val logPattern: String,
    @param:Value("\${logging.interval}") private val interval: Int,
    @param:Value("\${logging.modulate}") private val modulate: Boolean,
    @param:Value("\${logging.fileMaxSize}") private val maxFileSize: String,
    @param:Value("\${logging.maxFile}") private val maxFile: String
) {
    fun toLog4jLevel(value: String): Level {
        return try {
            Level.valueOf(value.uppercase())
        } catch (ex: IllegalArgumentException) {
            Level.INFO
        }
    }

    fun enableFileLoggingForClass(dynamicLogRequest: DynamicLogRequest): String {
        val logger = Class.forName(dynamicLogRequest.className)

        val context = LogManager.getContext(false) as LoggerContext
        val config = context.configuration
        config.appenders

        // Layout định dạng log
        val layout = PatternLayout.newBuilder()
            .withPattern(logPattern)
            .withConfiguration(config)
            .build()


        // Chính sách rolling theo dung lượng
        val sizePolicy = SizeBasedTriggeringPolicy.createPolicy(maxFileSize)

        // Chính sách rolling theo thời gian
        val timePolicy = TimeBasedTriggeringPolicy
            .newBuilder()
            .withInterval(interval)
            .withModulate(modulate).build()

        // Gộp lại thành một composite
        val compositePolicy = CompositeTriggeringPolicy.createPolicy(sizePolicy, timePolicy)

        // Chiến lược rollover
        val strategy = DefaultRolloverStrategy.newBuilder()
            .withMax(maxFile)
            .withConfig(config)
            .build()

        // Appender mới
        val filePath = logger.simpleName
        val appender = RollingFileAppender.newBuilder()
            .setName("${filePath}FileAppender")
            .withFileName("${servicePath}/$filePath")
            .withFilePattern("${servicePath}/$filePath-$filePatternSuffix")
            .setLayout(layout)
            .withPolicy(compositePolicy)
            .withStrategy(strategy)
            .setConfiguration(config)
            .build()
        appender.start()

        // Tạo LoggerConfig riêng cho class
        val loggerName = logger.name
        val logLevel = toLog4jLevel(dynamicLogRequest.logLevel!!)
        val loggerConfig = LoggerConfig(loggerName, logLevel, false)
        loggerConfig.addAppender(appender, logLevel, null)
        config.addLogger(loggerName, loggerConfig)
        context.updateLoggers()
        return "enable  File Logging Success"
    }

    fun disableFileLoggingForClass(dynamicLogRequest: DynamicLogRequest): String {
        val logger = Class.forName(dynamicLogRequest.className)
        val loggerName = logger.name
        val context = LogManager.getContext(false) as LoggerContext
        val config = context.configuration

        // Kiểm tra logger có tồn tại không
        val loggerConfig = config.getLoggerConfig(loggerName)
        if (loggerConfig == null) {
            throw NotFoundException("logger.notFound", "Không tìm thấy cấu hình logger cho $loggerName")
        }

        // Xoá appender nếu có
        val appenderName = "${logger.simpleName}FileAppender"

        // Kiểm tra appender có tồn tại trong logger này không
        if (loggerConfig.appenders.containsKey(appenderName)) {
            // Dừng appender
            loggerConfig.removeAppender(appenderName)
            config.appenders[appenderName]?.stop()
            config.appenders.remove(appenderName)
            context.updateLoggers()
            return "File logging disabled for $loggerName"
        }
        return "No file appender found for $loggerName"
    }


}