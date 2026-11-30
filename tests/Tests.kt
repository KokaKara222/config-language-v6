/** Проверяет числа, включая ноль и числа длиннее Long. */
fun checkNumbers() {
    val samples = listOf("0", "42", "0007", "123456789012345678901234567890")
    samples.forEach { text ->
        check(parseConfig(text) == NumberValue(text.toBigInteger()))
    }
}

/** Проверяет пустые словари, вложенность и допустимые имена. */
fun checkDictionaries() {
    check(parseConfig("\$[]") == DictionaryValue(emptyMap()))
    val text = "\$[port: 8080, server: \$[workers: 4], X_1: 0,]"
    val expected = DictionaryValue(linkedMapOf(
        "port" to NumberValue("8080".toBigInteger()),
        "server" to DictionaryValue(mapOf("workers" to NumberValue("4".toBigInteger()))),
        "X_1" to NumberValue("0".toBigInteger())
    ))
    check(parseConfig(text) == expected)
}

/** Проверяет ошибки синтаксиса и повторные ключи. */
fun checkErrors() {
    val samples = listOf(
        "", "-1", "1.5", "1 2", "\$[_name: 1]", "\$[1name: 1]",
        "\$[a 1]", "\$[a: 1 b: 2]", "\$[a: 1", "\$[a: 1, a: 2]",
        "\$[a: 1,,]", "\$[a: ?]"
    )
    samples.forEach { text ->
        check(runCatching { parseConfig(text) }.isFailure) { "Принят неверный текст: $text" }
    }
    val error = runCatching { parseConfig("\$[a: ?]") }.exceptionOrNull()
    check(error?.message?.contains("Строка 1, столбец") == true)
}

/** Запускает тесты проекта. */
fun main() {
    checkNumbers()
    checkDictionaries()
    checkErrors()
    checkConstants()
    checkConstantErrors()
    checkXml()
    checkExamples()
    println("Все тесты пройдены")
}
