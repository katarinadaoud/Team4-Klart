package no.uio.ifi.in2000.team4.utils

fun readResource(path: String): String {
    return object {}.javaClass.getResource(path)?.readText()
        ?: throw IllegalStateException("Could not find file: $path: $path")
}