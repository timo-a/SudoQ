package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType
import java.io.File

/**
 * Parser for Samurai Sudoku compares file content with template to get the values.
 */
class ParserSolverSudokuSamurai {

    fun parseSudoku(
        content: String,
        type: SudokuType,
        complexity: Complexity = Complexity.arbitrary
    ): SolverSudoku {

        val path = "persistence/code/samurai.pretty.template"

        val file = File(javaClass.classLoader.getResource(path)!!.file)
            .also { require(it.exists()) }
        val template : String = file.readText()

        require(template.length == content.length) { "content must have as many characters as the template" }
        val (data, format) = template.zip(content).partition { (t,_) -> t == '_' }
        val values = data.map { it.second }

        require(format.all { (t,c) -> t == c }) { "formatting characters must match exactly" }
        require(values.all { it in ('1'..'9') + listOf('.') }) { "data must be digits" }

        val row0To5 = (0..8) + (12..20).toList()
        val row678  = (0..20).toList()
        val row9To11 = (6..14).toList()
        val xIndices = listOf(
            row0To5,  row0To5,  row0To5,  row0To5,  row0To5,  row0To5,
            row678,   row678,   row678,
            row9To11, row9To11, row9To11,
            row678,   row678,   row678,
            row0To5,  row0To5,  row0To5,  row0To5,  row0To5,  row0To5
        )
        val positions : List<Position> = xIndices.zip(0..20)
            .flatMap { (xList, y) -> xList.map { Position[it, y] } }

        val positionMapBuilder = PositionMap.Builder<CellWithOptionalSolution>(Position[21, 21])

        values.zip(positions).forEach { (v, pos) -> positionMapBuilder.put(pos, parseCell(v, pos)) }

        val positionMap = positionMapBuilder.build()

        return SolverSudoku(type, complexity, positionMap, SolverSudoku.Initialization.NEW_CANDIDATES)
    }

    private fun parseCell(value: Char, position: Position): CellWithOptionalSolution {

        fun createCell(editable: Boolean, solution: Int): CellWithOptionalSolution =
            CellWithOptionalSolution(
                editable = editable,
                solution = solution,
                id = position.y * 21 + position.x,
                numberOfValues = 9
            )

        return when (value) {
            '.' -> createCell(
                editable = true,
                solution = CellWithOptionalSolution.EMPTYVAL
            )
            in '1'..'9' -> createCell(
                editable = false,
                solution = value.digitToInt() - 1
            )
            else -> throw IllegalArgumentException("Error parsing $position: Invalid cell string: $value")
        }
    }
}
