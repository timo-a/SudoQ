package de.sudoq.model.testutils.sudokuloading.impl

private const val NORMAL_DIGITS = "0123456789"
private const val SUPERSCRIPT_DIGITS = "⁰¹²³⁴⁵⁶⁷⁸⁹"

// --- Char Extensions ---

/** Converts a superscript Char to its numeric Int value (0..9), or null if invalid. */
fun Char.superscriptToInt(): Int = requireNotNull(SUPERSCRIPT_DIGITS.indexOf(this).takeIf { it != -1 }) { "Char must be in \"⁰¹²³⁴⁵⁶⁷⁸⁹\"." }