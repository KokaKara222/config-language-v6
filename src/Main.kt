import kotlin.system.exitProcess

/** Читает stdin и выводит XML; ошибки направляет в stderr. */
fun main() {
    try {
        val text = System.`in`.bufferedReader().readText()
        print(toXml(parseConfig(text)))
    } catch (error: IllegalArgumentException) {
        System.err.println("Ошибка: ${error.message}")
        exitProcess(1)
    }
}
