package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position

abstract class Parser4 : ParserSquare() {

    fun parseCells(content: String): List<Pair<Position, CellData>> {
        val cells = lex(content)

        val cellDataStream : List<Pair<Position, CellData>> = cells.flatMapIndexed { rowIndex, row ->
            row.mapIndexed { cellIndex, cell ->
                val pos = Position[cellIndex, rowIndex]
                Pair(pos, parseCellData(cell, pos))
            }
        }

        return cellDataStream
    }

    fun lex(content: String): List<List<String>> {
        val cells = lexer.parse(content, 4).cells
        check(cells.size == 4)
        for (row in cells)
            check(row.size == 4)
        return cells
    }


    private fun ParsedCellData.toCellData(position: Position): CellData {
        return CellData(
            id = position.y * 4 + position.x,
            numberOfValues = 4,
            editable = this.editable,
            solution = this.solution,
            notes = this.notes
        )

    }

    protected fun parseCellData(cell: String, position: Position): CellData {
        val value = cell.trimEnd()
        require(value.isNotBlank()) { "Error parsing $position: Cell must not be empty." }
        require(value.length <= 4) { "Error parsing $position: Cell must not be longer than 4 chars." }

        val parsed = when {
            //solution unknown, no notes
            value == "." -> ParsedCellData(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL,
                notes = emptyList()
            )

            //solution unknown, only notes
            value.all { c -> c in "¹²³⁴" } -> ParsedCellData(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL,
                notes = value.map { noteSymbolToIndex(it) }
            )

            //solution known and filled in
            value in "1".."4" -> ParsedCellData(
                editable = false,
                solution = value.first().digitToInt() - 1,
                notes = emptyList()
            )

            //solution known, but not filled in
            value.length == 2 && value.first() == '.' && value.last() in '1'..'4' -> ParsedCellData(
                editable = value.first() == '.',
                solution = value.last().digitToInt() - 1,
                notes = emptyList()
            )

            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $cell")
        }
        return parsed.toCellData(position)
    }

    private fun noteSymbolToIndex(c: Char): Int {
        return when (c) {
            '¹' -> 0
            '²' -> 1
            '³' -> 2
            '⁴' -> 3
            else -> throw IllegalStateException()
        }
    }

}
