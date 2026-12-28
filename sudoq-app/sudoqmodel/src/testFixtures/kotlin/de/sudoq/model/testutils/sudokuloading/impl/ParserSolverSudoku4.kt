package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType

class ParserSolverSudoku4 {

    fun parseSudoku(
        content: String,
        type: SudokuType,
        complexity: Complexity = Complexity.arbitrary
    ): SolverSudoku {
        val lexer = GridLexer()
        val cells = lexer.parse(content, 4).cells
        check(cells.size == 4)
        for (row in cells)
            check(row.size == 4)

        val positionMapBuilder = PositionMap.Builder<CellWithOptionalSolution>(Position[4, 4])

        cells.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { cellIndex, cell ->
                val pos = Position[cellIndex, rowIndex]
                positionMapBuilder.put(pos, parseCell(cell, pos))
            }
        }

        val positionMap = positionMapBuilder.build()

        return SolverSudoku(type, complexity, positionMap, SolverSudoku.Initialization.USE_EXISTING)
    }

    private fun parseCell(cell: String, position: Position): CellWithOptionalSolution {
        val value = cell.trimEnd()
        require(value.isNotBlank()) { "Error parsing $position: Cell must not be empty." }

        fun createCell(editable: Boolean, solution: Int): CellWithOptionalSolution =
            CellWithOptionalSolution(
                editable = editable,
                solution = solution,
                id = position.y * 4 + position.x,
                numberOfValues = 4
            )

        val notes = value.filter { it in "¹²³⁴" }
        val mainPart = value.filterNot { it in "¹²³⁴" }

        val c = when {
            mainPart == "." || mainPart.isEmpty() -> createCell(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL
            )

            mainPart.last() in '1'..'4' && (mainPart.length == 1 || mainPart.first() == '.') -> createCell(
                editable = mainPart.first() == '.',
                solution = mainPart.last().digitToInt() - 1
            )

            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $cell")
        }

        for (ch in notes) {
            val noteIndex = when (ch) {
                '¹' -> 0
                '²' -> 1
                '³' -> 2
                '⁴' -> 3
                else -> -1
            }
            if (noteIndex >= 0) {
                c.toggleNote(noteIndex)
            }
        }

        return c
    }
}
