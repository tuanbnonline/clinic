package vn.vietlife.utils.string

import java.text.Normalizer


fun CharSequence.normalizeAndRemoveDiacritics(): String {
    val normalizedString = Normalizer.normalize(this, Normalizer.Form.NFD)
    val pattern = "\\p{InCombiningDiacriticalMarks}+".toRegex()
    return pattern.replace(normalizedString, "")
}
