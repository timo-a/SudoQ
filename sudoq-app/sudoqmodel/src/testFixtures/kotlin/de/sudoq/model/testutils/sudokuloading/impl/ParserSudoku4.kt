package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.sudoku.Cell
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.Sudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuType

class ParserSudoku4 : Parser4() {

    fun parseSudoku(
        content: String,
        type: SudokuType,
        complexity: Complexity = Complexity.arbitrary,
        id: Int
    ): Sudoku {
        val cellDataStream : List<Pair<Position, CellData>> = parseCells(content)

        val positionMap = cellDataStream.associateTo(HashMap()) { Pair(it.first, it.second.toCell()) }

        return Sudoku(id, 0, type, complexity, positionMap)
    }

    private fun CellData.toCell() : Cell {
        return Cell(
            editable = this.editable,
            solution = this.solution,
            id = this.id,
            numberOfValues = this.numberOfValues
        ).apply {
            this@toCell.notes.forEach { toggleNote(it) }
        }
    }

}
