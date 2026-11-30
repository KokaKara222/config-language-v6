import java.io.StringWriter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Преобразует вычисленное значение в XML с единственным корнем config. */
fun toXml(value: Value): String {
    val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
    val root = document.createElement("config")
    document.appendChild(root)
    root.appendChild(valueElement(document, value))
    val transformer = TransformerFactory.newInstance().newTransformer()
    transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
    transformer.setOutputProperty(OutputKeys.INDENT, "yes")
    val writer = StringWriter()
    transformer.transform(DOMSource(document), StreamResult(writer))
    return writer.toString()
}

/** Сохраняет тип значения и порядок записей словаря в XML. */
fun valueElement(document: Document, value: Value): Element = when (value) {
    is NumberValue -> document.createElement("number").apply {
        textContent = value.number.toString()
    }
    is DictionaryValue -> document.createElement("dictionary").apply {
        value.entries.forEach { (name, child) ->
            val entry = document.createElement("entry")
            entry.setAttribute("name", name)
            entry.appendChild(valueElement(document, child))
            appendChild(entry)
        }
    }
}
