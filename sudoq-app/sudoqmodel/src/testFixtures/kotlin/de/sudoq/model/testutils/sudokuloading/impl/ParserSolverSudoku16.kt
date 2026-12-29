package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType

class ParserSolverSudoku16 {

    fun parseSudoku(content: String,
                    type: SudokuType,
                    complexity: Complexity = Complexity.arbitrary): SolverSudoku {
        val lexer = GridLexer()
        val cells = lexer.parse(content, 16).cells
        check(cells.size == 16)
        for (row in cells)
            check(row.size == 16)

        val positionMapBuilder = PositionMap.Builder<CellWithOptionalSolution>(Position[16, 16])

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
        require(value.length <= 2) { "Error parsing $position: Cell must not be longer than 2 char. Notes not supported yet. " }

        fun createCell(editable: Boolean, solution: Int): CellWithOptionalSolution =
            CellWithOptionalSolution(
                editable = editable,
                solution = solution,
                id = position.hashCode(),
                numberOfValues = 16)

        return when {
            //solution unknown, no notes
            value == "." -> createCell(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL
            )

            //solution known and filled in
            value.length == 1 && value.first().is16Value() -> createCell(
                editable = false,
                solution = value.last().digitToInt(radix = 17) - 1 //17 so 'G' -> 16 and not '10' -> 16
            )

            //solution known but not filled in
            value.length == 2 && value.first() == '.' && value.last().is16Value() -> createCell(
                editable = true,
                solution = value.last().digitToInt(radix = 17) - 1 //17 so 'G' -> 16 and not '10' -> 16
            )

            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $cell")
        }
    }

    fun Char.is16Value(): Boolean = this in '1'..'9' || this in 'A'..'G'
}