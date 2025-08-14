package vn.vietlife.utils.string

import java.util.*

class StringUtils {
    companion object {
        fun isValidUuid(uuid: String): Boolean = runCatching { UUID.fromString(uuid.trim()) }.isSuccess
    }
}