import generated.ConfigLexer
import generated.ConfigParser
import org.antlr.v4.runtime.BaseErrorListener
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.RecognitionException
import org.antlr.v4.runtime.Recognizer

/** Останавливает разбор при первой лексической или синтаксической ошибке. */
object ConfigErrorListener : BaseErrorListener() {
    /** Сообщает строку, столбец и причину ошибки. */
    override fun syntaxError(
        recognizer: Recognizer<*, *>?,
        offendingSymbol: Any?,
        line: Int,
        charPositionInLine: Int,
        msg: String?,
        error: RecognitionException?
    ) {
        throw IllegalArgumentException(
            "Строка $line, столбец ${charPositionInLine + 1}: $msg"
        )
    }
}

/** Разбирает всю программу и вычисляет константы в порядке объявления. */
fun parseConfig(text: String): Value {
    val lexer = ConfigLexer(CharStreams.fromString(text))
    lexer.removeErrorListeners()
    lexer.addErrorListener(ConfigErrorListener)
    val parser = ConfigParser(CommonTokenStream(lexer))
    parser.removeErrorListeners()
    parser.addErrorListener(ConfigErrorListener)
    val program = parser.program()
    val constants = linkedMapOf<String, Value>()
    program.declaration().forEach { declaration ->
        val name = declaration.NAME().text
        require(name !in constants) { "Повторное объявление константы: $name" }
        constants[name] = readValue(declaration.value(), constants)
    }
    return readValue(program.value(), constants)
}

/** Преобразует число, словарь или ссылку на ранее объявленную константу. */
fun readValue(context: ConfigParser.ValueContext, constants: Map<String, Value>): Value {
    context.NUMBER()?.let { return NumberValue(it.text.toBigInteger()) }
    context.reference()?.let {
        val name = it.NAME().text
        return constants[name] ?: throw IllegalArgumentException("Неизвестная константа: $name")
    }
    return readDictionary(context.dictionary(), constants)
}

/** Собирает словарь; ссылки разрешаются в таблице глобальных констант. */
fun readDictionary(
    context: ConfigParser.DictionaryContext,
    constants: Map<String, Value>
): DictionaryValue {
    val entries = linkedMapOf<String, Value>()
    context.entry().forEach { entry ->
        val name = entry.NAME().text
        require(name !in entries) { "Повторяющееся имя: $name" }
        entries[name] = readValue(entry.value(), constants)
    }
    return DictionaryValue(entries)
}
