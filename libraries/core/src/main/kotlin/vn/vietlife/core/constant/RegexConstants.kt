package vn.vietlife.core.constant

class RegexConstants {
    companion object {
        const val PASSWORD_REGEX =  "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!?.*_-])[A-Za-z\\d@#$%^&+=!?.*_-]{12,}$"
    }
}