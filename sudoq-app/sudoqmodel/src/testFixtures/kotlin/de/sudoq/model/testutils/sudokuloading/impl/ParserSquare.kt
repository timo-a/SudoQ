package de.sudoq.model.testutils.sudokuloading.impl

abstract class ParserSquare {

    protected val lexer = GridLexer()

    data class ParsedCellData(
        val editable: Boolean,
        val solution: Int,
        val notes: List<Int>
    ) : ParserSquare()

    data class CellData(
        val id: Int,
        val numberOfValues: Int,
        val editable: Boolean,
        val solution: Int,
        val notes: List<Int>
    ) : ParserSquare()

}