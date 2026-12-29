package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position

abstract class Parser16 : ParserSquare() {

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
        val cells = lexer.parse(content, 16).cells
        check(cells.size == 16)
        for (row in cells)
            check(row.size == 16)
        return cells
    }

    fun Char.is16Value(): Boolean = this in '1'..'9' || this in 'A'..'G'

    private fun ParsedCellData.toCellData(position: Position): CellData {
        return CellData(
            id = position.y * 16 + position.x,
            numberOfValues = 16,
            editable = this.editable,
            solution = this.solution,
            notes = this.notes
        )
    }

    protected fun parseCellData(cell: String, position: Position): CellData {
        val value = cell.trimEnd()
        require(value.isNotBlank()) { "Error parsing $position: Cell must not be empty." }
        require(value.length <= 2) { "Error parsing $position: Cell must not be longer than 2 char. Notes not supported yet. " }

        val parsed = when {
            value == "." -> ParsedCellData(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL,
                notes = emptyList()
            )
            value.length == 1 && value.first().is16Value() -> ParsedCellData(
                editable = false,
                solution = value.last().digitToInt(radix = 17) - 1,
                notes = emptyList()
            )
            value.length == 2 && value.first() == '.' && value.last().is16Value() -> ParsedCellData(
                editable = value.first() == '.',
                solution = value.last().digitToInt(radix = 17) - 1,
                notes = emptyList()
            )
            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $cell")
        }
        return parsed.toCellData(position)
    }
}
