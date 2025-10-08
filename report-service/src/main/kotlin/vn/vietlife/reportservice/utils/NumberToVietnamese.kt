package vn.vietlife.reportservice.utils

object NumberToVietnamese {

    private val chuSo = arrayOf(
        "không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"
    )

    private val hang = arrayOf(
        "", "nghìn", "triệu", "tỷ"
    )

    fun readNumber(number: Long): String {
        if (number == 0L) return "Không đồng"

        var n = number
        var result = ""
        var i = 0

        while (n > 0) {
            val threeDigits = (n % 1000).toInt()
            if (threeDigits != 0) {
                val prefix = readThreeDigits(threeDigits)
                result = "$prefix ${hang[i]} $result"
            }
            n /= 1000
            i++
            if (i == 4) i = 1 // sau tỷ thì lặp lại nghìn, triệu, tỷ
        }

        // Chuẩn hóa chuỗi kết quả
        val text = result.trim().replace("\\s+".toRegex(), " ")
        return text.replaceFirstChar { it.uppercase() } + " đồng"
    }

    private fun readThreeDigits(number: Int): String {
        val tram = number / 100
        val chuc = (number % 100) / 10
        val donVi = number % 10

        val sb = StringBuilder()

        if (tram > 0) {
            sb.append("${chuSo[tram]} trăm")
            if (chuc == 0 && donVi != 0) sb.append(" lẻ")
        }

        when (chuc) {
            0 -> if (tram == 0 && donVi != 0) sb.append(chuSo[donVi])
            1 -> sb.append(" mười")
            in 2..9 -> sb.append(" ${chuSo[chuc]} mươi")
        }

        when (donVi) {
            0 -> {}
            1 -> {
                if (chuc != 0 && chuc != 1) sb.append(" mốt")
                else if (chuc == 0) sb.append(" ${chuSo[donVi]}")
                else sb.append(" một")
            }

            4 -> {
                if (chuc != 0 && chuc != 1) sb.append(" tư") else sb.append(" ${chuSo[donVi]}")
            }

            5 -> {
                if (chuc == 0) sb.append(" ${chuSo[donVi]}") else sb.append(" lăm")
            }

            else -> sb.append(" ${chuSo[donVi]}")
        }

        return sb.toString().trim()
    }
}
