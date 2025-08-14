package vn.vietlife.utils.string

import java.util.*

fun String.toUuidOrNull(): UUID? =
    runCatching { UUID.fromString(trim()) }.getOrNull()