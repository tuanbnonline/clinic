package vn.vietlife.utils.string

class StringFormat {
    companion object {
        fun addWildcards(input: String?, lowercase: Boolean = true): String {
            return if (input.isNullOrBlank()) {
                "%"
            } else {
                val output = if (lowercase) input.trim().lowercase() else input.trim()
                "%$output%"
            }
        }
    }
}