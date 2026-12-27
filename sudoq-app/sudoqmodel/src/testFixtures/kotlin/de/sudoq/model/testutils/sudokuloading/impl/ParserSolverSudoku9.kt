package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType

class ParserSolverSudoku9 {

    fun parseSudoku(
        content: String,
        type: SudokuType,
        complexity: Complexity = Complexity.arbitrary
    ): SolverSudoku {
        val lexer = GridLexer()
        val cells = lexer.parse(content, 9).cells
        check(cells.size == 9)
        for (row in cells)
            check(row.size == 9)

        val positionMapBuilder = PositionMap.Builder<CellWithOptionalSolution>(Position[9, 9])

        cells.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { cellIndex, cell ->
                val pos = Position[cellIndex, rowIndex]
                positionMapBuilder.put(pos, parseCell(cell, pos))
            }
        }

        val positionMap = positionMapBuilder.build()

        return SolverSudoku(type, complexity, positionMap, SolverSudoku.Initialization.NEW_CANDIDATES)
    }

    private fun parseCell(cell: String, position: Position): CellWithOptionalSolution {
        val value = cell.trimEnd()
        require(value.isNotBlank()) { "Error parsing $position: Cell must not be empty." }
        require(value.length <= 2) { "Error parsing $position: Cell must not be longer than 2 char. Notes not supported yet. " }

        fun createCell(editable: Boolean, solution: Int): CellWithOptionalSolution =
            CellWithOptionalSolution(
                editable = editable,
                solution = solution,
                id = position.y * 9 + position.x,
                numberOfValues = 9
            )

        return when {
            value == "." -> createCell(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL
            )

            value.last() in '1'..'9' && (value.length == 1 || value.first() == '.') -> createCell(
                editable = value.first() == '.',
                solution = value.last().digitToInt() - 1
            )

            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $cell")
        }
    }
}
