package vn.vietlife.`word-utils`

import com.deepoove.poi.XWPFTemplate
import com.deepoove.poi.config.Configure
import com.deepoove.poi.config.ConfigureBuilder
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy
import com.deepoove.poi.policy.RenderPolicy
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream

class WordUtils {
    companion object {
        fun exportWord(
            template: String,
            data: MutableMap<String, Any?>,
            renderPolicy: Map<Array<String>, RenderPolicy>? = null,
            configure: Configure? = null,
        ): ByteArray {
            val config = configure ?: Configure.builder()
                .useSpringEL()
                .apply {
                    applyPolicy(this, renderPolicy)
                }.build()
            val templateResource: Resource = ClassPathResource("poi-tl/${template}")

            return renderTemplate(templateResource.inputStream, data, config)
        }

        private fun applyPolicy(builder: ConfigureBuilder, renderPolicy: Map<Array<String>, RenderPolicy>?) {
            if (renderPolicy != null) {
                renderPolicy.forEach { (tagNames, policy) -> builder.bind(policy, *tagNames) }
            } else {
                val loopRowTableRenderPolicy = LoopRowTableRenderPolicy()
                builder.bind("d", loopRowTableRenderPolicy)
            }
        }

        @Throws(IOException::class)
        fun renderTemplate(
            inputStream: InputStream?,
            data: MutableMap<String, Any?>,
            configure: Configure
        ): ByteArray {
            val out = ByteArrayOutputStream()
            val template: XWPFTemplate = XWPFTemplate.compile(inputStream, configure).render(data)
            template.writeAndClose(out)
            return out.toByteArray()
        }

    }
}