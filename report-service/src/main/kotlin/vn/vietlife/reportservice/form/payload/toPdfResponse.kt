package vn.vietlife.reportservice.form.payload

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import java.net.URLEncoder
import java.text.Normalizer

fun String.asAsciiFallback(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{M}+".toRegex(), "") // remove accents
        .replace("[^\\x20-\\x7E]".toRegex(), "_") // replace other unicode

fun String.encodeUtf8(): String =
    URLEncoder.encode(this, "UTF-8").replace("+", "%20")

fun ByteArray.toPdfResponse(filename: String): ResponseEntity<ByteArray> {
    val ascii = filename.asAsciiFallback()
    val utf8 = filename.encodeUtf8()

    val contentDisposition = """attachment; filename="$ascii"; filename*=UTF-8''$utf8"""

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
        .contentType(MediaType.APPLICATION_PDF)
        .body(this)
}

fun ByteArray.toXlsResponse(filename: String): ResponseEntity<ByteArray> {
    val ascii = filename.asAsciiFallback()
    val utf8 = filename.encodeUtf8()

    val contentDisposition = """attachment; filename="$ascii"; filename*=UTF-8''$utf8"""

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
        .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(this)
}