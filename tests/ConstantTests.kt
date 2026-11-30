/** Проверяет ссылки на числовые константы, цепочки и вложенные словари. */
fun checkConstants() {
    check(parseConfig("n: 42 @(n)") == NumberValue("42".toBigInteger()))
    check(parseConfig("a: 7 b: @(a) @(b)") == NumberValue("7".toBigInteger()))
    check(parseConfig("empty: \$[] @(empty)") == DictionaryValue(emptyMap()))
    val text = "n: 9 d: \$[inner: \$[v: @(n)]] \$[left: @(d), right: @(d)]"
    val nested = DictionaryValue(mapOf(
        "inner" to DictionaryValue(mapOf("v" to NumberValue("9".toBigInteger())))
    ))
    check(parseConfig(text) == DictionaryValue(mapOf("left" to nested, "right" to nested)))
    check(parseConfig("n: 1 \$[n: 2, copy: @(n)]") == DictionaryValue(mapOf(
        "n" to NumberValue("2".toBigInteger()), "copy" to NumberValue("1".toBigInteger())
    )))
}

/** Проверяет неизвестные имена, повторы, циклы и повреждённые ссылки. */
fun checkConstantErrors() {
    val samples = listOf(
        "@(missing)", "n: 1 n: 2 @(n)", "a: @(b) b: 1 @(a)",
        "a: @(a) @(a)", "n: 1", "n: 1 @(n", "n: 1 @()",
        "\$[a: @(missing)]", "a: \$[v: @(a)] @(a)"
    )
    samples.forEach { text ->
        check(runCatching { parseConfig(text) }.isFailure) { "Принят неверный текст: $text" }
    }
}
