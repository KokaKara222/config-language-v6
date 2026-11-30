import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/** Проверяет XML независимым DOM-парсером, включая пустые и вложенные словари. */
fun checkXml() {
    val samples = listOf("0", "\$[]", "n: 7 \$[a: @(n), b: \$[c: 8]]")
    samples.forEach { text ->
        val expected = parseConfig(text)
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
            toXml(expected).byteInputStream(Charsets.UTF_8)
        )
        check(document.documentElement.tagName == "config")
        val child = childElements(document.documentElement).single()
        check(readXmlValue(child) == expected)
    }
}

/** Возвращает только дочерние элементы без пробелов форматирования. */
fun childElements(element: Element): List<Element> =
    (0 until element.childNodes.length).mapNotNull { element.childNodes.item(it) as? Element }

/** Восстанавливает значение из XML для независимой проверки формата. */
fun readXmlValue(element: Element): Value = when (element.tagName) {
    "number" -> NumberValue(element.textContent.toBigInteger())
    "dictionary" -> DictionaryValue(childElements(element).associate { entry ->
        check(entry.tagName == "entry")
        entry.getAttribute("name") to readXmlValue(childElements(entry).single())
    })
    else -> error("Неожиданный элемент: ${element.tagName}")
}

/** Проверяет значения двух конфигураций из разных предметных областей. */
fun checkExamples() {
    val server = parseConfig(File("examples/server.conf").readText()) as DictionaryValue
    check(server.entries["port"] == NumberValue("8080".toBigInteger()))
    val pool = server.entries.getValue("pool") as DictionaryValue
    check(pool.entries["workers"] == NumberValue("4".toBigInteger()))
    val school = parseConfig(File("examples/school.conf").readText()) as DictionaryValue
    check(school.entries["students"] == NumberValue("25".toBigInteger()))
    val classrooms = school.entries.getValue("classrooms") as DictionaryValue
    check(classrooms.entries["first"] == classrooms.entries["second"])
}
