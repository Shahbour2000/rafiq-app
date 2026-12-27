package com.rafiq.app.core.domain.content

private val ADDRESS = Regex("""https://[^\s(),]*[^\s(),.;:]""")

/** Where the web addresses sit in a stored attribution line, so a screen can make them links. */
fun webAddresses(line: String): List<IntRange> = ADDRESS.findAll(line).map { it.range }.toList()
