package simulator

import java.time.LocalDate
import java.time.LocalDateTime

sealed interface DataSimulator {
    fun generateString(format: FormatString? = null): String
    fun generateNumber(): Number
    fun generateIntInRange(min: Int = Int.MIN_VALUE, max: Int = Int.MAX_VALUE): Int
    fun generateBoolean(): Boolean
    fun generatePastLocalDate(maxDaysBack: Int = 3650): LocalDate
    fun generatePastLocalDateTime(): LocalDateTime

    enum class FormatString {
        EMAIL,
        DATE,
        DATETIME,
        URI,
        WORD
    }
}