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

        return SolverSudoku(type, complexity, positionMap, SolverSudoku.Initialization.USE_EXISTING)
    }

    private fun parseCell(cell: String, position: Position): CellWithOptionalSolution {
        val value = cell.trimEnd()
        require(value.isNotBlank()) { "Error parsing $position: Cell must not be empty." }
        require(value.length <= 9) { "Error parsing $position: Cell must not be longer than 9 chars." }

        fun createCell(editable: Boolean, solution: Int): CellWithOptionalSolution =
            CellWithOptionalSolution(
                editable = editable,
                solution = solution,
                id = position.y * 9 + position.x,
                numberOfValues = 9
            )

        return when {
            //solution unknown, no notes
            value == "." -> createCell(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL
            )

            //solution unknown, only notes
            value.all { c -> c in "¹²³⁴⁵⁶⁷⁸⁹" } -> {
                val cell = createCell(
                    editable = true,
                    solution = CellWithOptionalSolution.EMPTYVAL
                )
                value.forEach { cell.toggleNote(noteSymbolToIndex(it)) }
                cell
            }

            //solution known and filled in
            value in "1".."9" -> createCell(
                editable = false,
                solution = value.first().digitToInt() - 1
            )

            //solution known, but not filled in
            value.length == 2 && value.first() == '.' && value.last() in '1'..'9' -> createCell(
                editable = value.first() == '.',
                solution = value.last().digitToInt() - 1
            )

            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $cell")
        }
    }

    fun noteSymbolToIndex(c : Char) : Int {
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
