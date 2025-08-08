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
            data: Map<String, Any>,
            renderPolicy: Map<String, RenderPolicy>? = null,
            configure: Configure? = null,
        ): ByteArray {
            val builder = Configure.builder().useSpringEL()

            if (renderPolicy != null) {
                renderPolicy.forEach { (tagName, policy) ->
                    builder.bind(tagName, policy)
                }
            } else {
                builder.bind("d", LoopRowTableRenderPolicy())
            }

            val config = configure ?: builder.build()
            val templateResource: Resource = ClassPathResource("poi-tl/$template")

            return renderTemplate(templateResource.inputStream, data, config)
        }

        @Throws(IOException::class)
        fun renderTemplate(
            inputStream: InputStream?,
            data: Map<String, Any>,
            configure: Configure
        ): ByteArray {
            val out = ByteArrayOutputStream()
            println("DATA TYPE: ${data["d"]!!::class.qualifiedName}")
            println("ELEMENT TYPE: ${(data["d"] as List<*>)[0]!!::class.qualifiedName}")
            val template: XWPFTemplate = XWPFTemplate.compile(inputStream, configure).render(data)
            template.writeAndClose(out)
            return out.toByteArray()
        }
    }
}

//class WordUtils {
//    companion object {
//        fun exportWord(
//            template: String,
//            data: MutableMap<String, Any?>,
//            renderPolicy: Map<Array<String>, RenderPolicy>? = null,
//            configure: Configure? = null,
//        ): ByteArray {
//            // Tối ưu hóa việc khởi tạo Configure
//            val config = configure ?: Configure.builder()
//                .useSpringEL()
//                .apply {
//                    // Áp dụng chính sách render được truyền vào, nếu có
//                    renderPolicy?.forEach { (tagNames, policy) ->
//                        this.bind(policy, *tagNames) // Đúng thứ tự: policy trước, tagNames sau
//                    }
//                }.build()
//
//            val templateResource: Resource = ClassPathResource("poi-tl/${template}")
//
//            return renderTemplate(templateResource.inputStream, data, config)
//        }
//
//        @Throws(IOException::class)
//        fun renderTemplate(
//            inputStream: InputStream?,
//            data: MutableMap<String, Any?>,
//            configure: Configure
//        ): ByteArray {
//            val out = ByteArrayOutputStream()
//            val template: XWPFTemplate = XWPFTemplate.compile(inputStream, configure).render(data)
//            template.writeAndClose(out)
//            return out.toByteArray()
//        }
//    }
//}