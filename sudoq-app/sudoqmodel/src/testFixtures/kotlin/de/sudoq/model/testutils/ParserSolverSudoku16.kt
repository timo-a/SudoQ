package de.sudoq.model.testutils

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType
import java.io.File

class ParserSolverSudoku16 {

    fun parseSudoku(file: File,
                    type: SudokuType,
                    complexity: Complexity): SolverSudoku {
        val content = file.readText()
        val lexer = GridLexer()
        val cells = lexer.parse(content, 16).cells
        check(cells.size == 16)
        for (row in cells)
            check(row.size == 16)

        val positionMapBuilder = PositionMap.Builder<CellWithOptionalSolution>(Position[16, 16])

        cells.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { cellIndex, cell ->
                val pos = Position[rowIndex, cellIndex]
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
                id = position.hashCode(),
                numberOfValues = 16)

        return when {
            value == "." -> createCell(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL
            )

            value.last() in '1'..'9' || value.last() in 'A'..'G' -> createCell(
                editable = value.first() == '.',
                solution = value.last().digitToInt(radix = 17) //17 so 'G' -> 16 and not '10' -> 16
            )

            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $cell")
        }
    }
}