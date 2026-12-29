package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.CellWithOptionalSolution
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType

class ParserSolverSudoku4 : Parser4() {

    fun parseSudoku(
        content: String,
        type: SudokuType,
        complexity: Complexity = Complexity.arbitrary
    ): SolverSudoku {
        val cellDataStream : List<Pair<Position, CellData>> = parseCells(content)

        val positionMapBuilder = PositionMap.Builder<CellWithOptionalSolution>(Position[4, 4])

        cellDataStream.forEach { pair ->
            positionMapBuilder.put(pair.first, pair.second.toCellWithOptionalSolution())
        }
        val positionMap = positionMapBuilder.build()

        return SolverSudoku(type, complexity, positionMap, SolverSudoku.Initialization.USE_EXISTING)
    }

    private fun CellData.toCellWithOptionalSolution() : CellWithOptionalSolution {
        return CellWithOptionalSolution(
            editable = this.editable,
            solution = this.solution,
            id = this.id,
            numberOfValues = this.numberOfValues
        ).apply {
            this@toCellWithOptionalSolution.notes.forEach { toggleNote(it) }
        }
    }

}
