package com.nuestroviaje.app.ui.train

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanishDate = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es"))

/** "2024-03-15" becomes "15 de marzo de 2024". */
fun prettyDate(isoDate: String?): String? =
    isoDate?.let { runCatching { LocalDate.parse(it).format(spanishDate) }.getOrDefault(it) }
