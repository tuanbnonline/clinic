package vn.vietlife.reportservice.utils

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.google.zxing.client.j2se.MatrixToImageWriter
import com.google.zxing.common.BitMatrix
import org.slf4j.LoggerFactory
import vn.vietlife.reportservice.constant.CodeKeys
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Base64
import javax.imageio.ImageIO

object CodeGenerator {

    private val logger = LoggerFactory.getLogger(this::class.java)
    private var lastDate: LocalDate? = null
    private var counter = 0
    private val dateFormatterYyMMdd = DateTimeFormatter.ofPattern("yyMMdd")

    /**
     * Generate QR Code as PNG Base64 string
     * @param data String Content of the QR Code
     * @param width Int Image width in pixels
     * @param height Int Image height in pixels
     * @return Base64 PNG string, or null if input is invalid or error occurs
     */
    fun generateQRCodeBase64(data: String?, width: Int = 300, height: Int = 300): String? {
        if (data.isNullOrEmpty()) {
            logger.error("generateQRCodeBase64: input data is null or empty")
            return null
        }
        return try {
            val bitMatrix: BitMatrix = MultiFormatWriter().encode(data, BarcodeFormat.QR_CODE, width, height)
            bitMatrixToBase64(bitMatrix)
        } catch (ex: WriterException) {
            logger.error("Failed to generate QR code for data: $data", ex)
            null
        }
    }

    /**
     * Generates a Code128 barcode with human-readable text below it
     * and returns the result as a Base64-encoded PNG string.
     *
     * This function manually expands barcode modules (bars) to ensure
     * a minimum width, making the barcode easier to scan when printed.
     *
     * @param data The content to encode.
     * @param targetWidth Desired total image width in pixels.
     * @param height Height of the barcode area (without text) in pixels.
     * @param fontHeight Height of the text printed below the barcode.
     * @param minModuleWidth Minimum width of each barcode module (bar).
     *
     * @return Base64-encoded PNG string, or null if input is invalid or an error occurs.
     */
    fun generateCode128WithTextBase64WideModules(
        data: String?,
        targetWidth: Int = 300,
        height: Int = 60,
        fontHeight: Int = 14,
        minModuleWidth: Int = 2
    ): String? {
        if (data.isNullOrEmpty()) {
            logger.error("generateCode128WithTextBase64WideModules: input data is null or empty")
            return null
        }

        return try {
            val writer = MultiFormatWriter()

            // Generate raw bitMatrix with width = 1 to extract original module pattern
            val bitMatrix = writer.encode(
                data,
                BarcodeFormat.CODE_128,
                1,
                height,
                mapOf(EncodeHintType.MARGIN to 10)
            )

            val moduleCount = bitMatrix.width

            // Calculate expanded module width (at least minModuleWidth)
            val moduleWidth = maxOf(minModuleWidth.toDouble(), targetWidth.toDouble() / moduleCount)

            // Final image width after module expansion
            val imageWidth = (moduleCount * moduleWidth).toInt()
            val totalHeight = height + fontHeight + 15  // 10px spacing above text

            val image = BufferedImage(imageWidth, totalHeight, BufferedImage.TYPE_INT_RGB)
            val g = image.createGraphics()

            // Fill background
            g.color = Color.WHITE
            g.fillRect(0, 0, imageWidth, totalHeight)
            g.color = Color.BLACK

            // Draw each expanded barcode module
            for (x in 0 until moduleCount) {
                if (bitMatrix.get(x, 0)) {
                    val x0 = (x * moduleWidth).toInt()
                    val x1 = ((x + 1) * moduleWidth).toInt()
                    g.fillRect(x0, 0, x1 - x0, height)
                }
            }

            // Draw human-readable text below the barcode
            // Enable smooth text for better printing quality
            g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            )

            // Change to Times New Roman, bold, larger font
            val font = Font("Times New Roman", Font.BOLD, fontHeight + 4)
            g.font = font

            val fm = g.fontMetrics
            val textWidth = fm.stringWidth(data)

            // Draw text centered under the barcode
            g.drawString(data, (imageWidth - textWidth) / 2, height + fontHeight + 4)
            g.dispose()

            val baos = ByteArrayOutputStream()
            ImageIO.write(image, "PNG", baos)
            Base64.getEncoder().encodeToString(baos.toByteArray())

        } catch (ex: Exception) {
            logger.error("Failed to generate wide-module Code128 barcode with text for data=$data", ex)
            null
        }
    }

    /**
     * Convert BitMatrix to PNG Base64 string
     * @param matrix BitMatrix ZXing BitMatrix
     * @return Base64 PNG string, or empty string if error occurs
     */
    private fun bitMatrixToBase64(matrix: BitMatrix): String? {
        return try {
            val byteArrayOutputStream = ByteArrayOutputStream()
            MatrixToImageWriter.writeToStream(matrix, "PNG", byteArrayOutputStream)
            Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray())
        } catch (ex: Exception) {
            logger.error("Failed to convert BitMatrix to Base64", ex)
            null
        }
    }

    /**
     * generateQrAndBarcode
     * @param registerOrderParams MutableMap<String, Any?>
     * @param barcodeReportUrl String
     */
    fun generateQrAndBarcode(
        registerOrderParams: MutableMap<String, Any?>,
        barcodeReportUrl: String
    ) {
        try {
            // Generate QR code Base64
            registerOrderParams[CodeKeys.QR_CODE_BASE64] =
                CodeGenerator.generateQRCodeBase64(barcodeReportUrl)

            // Generate Code128 barcode Base64 with text
            val registerCode = registerOrderParams["REGISTER_CODE"] as? String
            if (!registerCode.isNullOrBlank()) {
                registerOrderParams[CodeKeys.BARCODE_BASE64] =
                    CodeGenerator.generateCode128WithTextBase64WideModules(registerCode)
            } else {
                registerOrderParams[CodeKeys.BARCODE_BASE64] = null
            }
        } catch (ex: Exception) {
            logger.error("Failed to generate QR/Barcode for registerOrderParams=$registerOrderParams", ex)
        }
    }


    /**
     * Generate code with format: SITE_CODE + YYMMDD + 4-digit incremental number.
     * Counter resets to 0001 on a new day.
     *
     * @param siteCode String The site code prefix
     * @return Generated code string
     */
    @Synchronized
    fun generateIncrementalBySideCode(siteCode: Any?): String {
        if(siteCode == null) {
            return ""
        }
        val today = LocalDate.now()
        if (lastDate == null || lastDate != today) {
            counter = 1
            lastDate = today
        } else {
            counter++
            if (counter > 9999) counter = 1
        }

        val datePart = today.format(dateFormatterYyMMdd)
        val numberPart = "%04d".format(counter)
        return "$siteCode.$datePart.$numberPart"
    }
}
