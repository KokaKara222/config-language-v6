import java.math.BigInteger

/** Значение учебного конфигурационного языка. */
sealed interface Value

/** Неотрицательное целое число без ограничения разрядности. */
data class NumberValue(val number: BigInteger) : Value

/** Словарь, сохраняющий порядок записей исходного текста. */
data class DictionaryValue(val entries: Map<String, Value>) : Value
