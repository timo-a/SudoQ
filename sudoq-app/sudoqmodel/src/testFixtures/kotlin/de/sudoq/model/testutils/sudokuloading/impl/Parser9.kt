package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position

abstract class Parser9 : ParserSquare() {

    fun parseCells(content: String): List<Pair<Position, CellData>> {
        val cells = lex(content)

        return cells.flatMapIndexed { rowIndex, row ->
            row.mapIndexed { cellIndex, cell ->
                val pos = Position[cellIndex, rowIndex]
                Pair(pos, parseCellData(cell, pos))
            }
        }
    }

    fun lex(content: String): List<List<String>> {
        val cells = lexer.parse(content, 9).cells
        check(cells.size == 9)
        for (row in cells)
            check(row.size == 9)
        return cells
    }

    private fun ParsedCellData.toCellData(position: Position): CellData {
        return CellData(
            id = position.y * 9 + position.x,
            numberOfValues = 9,
            editable = this.editable,
            solution = this.solution,
            notes = this.notes
        )
    }

    protected fun parseCellData(cell: String, position: Position): CellData {
        val value = cell.trimEnd()
        require(value.isNotBlank()) { "Error parsing $position: Cell must not be empty." }
        require(value.length <= 9) { "Error parsing $position: Cell must not be longer than 9 chars." }

        val leadingDot = value.startsWith(".")
        val notes = value.filter { it in "¹²³⁴⁵⁶⁷⁸⁹" }
        val solutions = value.filter { it in '1'..'9' }
        val oneSolution = solutions.length == 1

        val parsed = when {
            // "."
            leadingDot && value.length == 1 -> ParsedCellData(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL,
                notes = emptyList()
            )
            // all notes
            value.length == notes.length -> ParsedCellData(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL,
                notes = value.map { noteSymbolToIndex(it) }
            )
            // just a solution
            value.length == 1 && oneSolution -> ParsedCellData(
                editable = false,
                solution = value.first().digitToInt() - 1,
                notes = emptyList()
            )
            // dot then solution
            value.length == 2 && leadingDot && oneSolution -> ParsedCellData(
                editable = true,
                solution = value.last().digitToInt() - 1,
                notes = emptyList()
            )
            // solution and notes
            value.length == notes.length + 1 && oneSolution -> ParsedCellData(
                editable = true,
                solution = solutions.first().digitToInt() - 1,
                notes = notes.map { noteSymbolToIndex(it) }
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
            '⁵' -> 4
            '⁶' -> 5
            '⁷' -> 6
            '⁸' -> 7
            '⁹' -> 8
            else -> throw IllegalStateException()
        }
    }
}
