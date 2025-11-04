package vn.vietlife.mq.kafka

import org.springframework.context.annotation.Condition
import org.springframework.context.annotation.ConditionContext
import org.springframework.context.annotation.Conditional
import org.springframework.core.env.ConfigurableEnvironment
import org.springframework.core.env.EnumerablePropertySource
import org.springframework.core.type.AnnotatedTypeMetadata

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Conditional(OnKafkaRetryConfiguredCondition::class)
annotation class ConditionalOnKafkaRetryConfigured(
    val prefix: String = ""
)

class OnKafkaRetryConfiguredCondition : Condition {
    override fun matches(context: ConditionContext, metadata: AnnotatedTypeMetadata): Boolean {
        val env = context.environment as? ConfigurableEnvironment ?: return false
        val prefix = metadata.getAnnotationAttributes(ConditionalOnKafkaRetryConfigured::class.java.name)
            ?.get("prefix") as? String ?: return false

        return env.propertySources
            .filterIsInstance<EnumerablePropertySource<*>>()
            .flatMap { it.propertyNames.asSequence() }
            .any { it.startsWith("$prefix.") }
    }
}
