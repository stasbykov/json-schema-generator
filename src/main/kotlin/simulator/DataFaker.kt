package simulator

import net.datafaker.Faker
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale
import java.util.concurrent.TimeUnit

class DataFaker(
    private val faker: Faker = Faker(Locale("ru"))
) : DataSimulator {

    override fun generateString(format: DataSimulator.FormatString?): String = when (format) {
        DataSimulator.FormatString.EMAIL -> faker.internet().emailAddress()
        DataSimulator.FormatString.DATE -> generatePastLocalDate().toString()
        DataSimulator.FormatString.DATETIME -> generatePastLocalDateTime().toString()
        DataSimulator.FormatString.URI -> faker.internet().url()
        DataSimulator.FormatString.WORD, null -> faker.lorem().word()
    }

    override fun generateNumber(): Number = faker.number().randomNumber()
    override fun generateIntInRange(min: Int, max: Int): Int = faker.number().numberBetween(min, max)

    override fun generateBoolean(): Boolean = faker.bool().bool()

    override fun generatePastLocalDate(maxDaysBack: Int): LocalDate {
        val pastDate = faker.timeAndDate().past(maxDaysBack.toLong(), TimeUnit.DAYS)
        return pastDate
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }

    override fun generatePastLocalDateTime(): LocalDateTime {
        return LocalDateTime.now()
    }
}