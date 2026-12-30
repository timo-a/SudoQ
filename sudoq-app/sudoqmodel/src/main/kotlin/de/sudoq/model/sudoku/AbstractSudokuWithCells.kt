package de.sudoq.model.sudoku

import de.sudoq.model.sudoku.sudokuTypes.SudokuType

abstract class AbstractSudokuWithCells<T: ICell>(
    type: SudokuType,
    cells: HashMap<Position, T> = HashMap(),
    protected val cellPositions: MutableMap<Int, Position> = HashMap()
): AbstractSudoku<T>(type) {

    /** Eine Map, welche jeder Position des Sudokus ein Feld zuweist */
    var cells: HashMap<Position, T> = cells
        private set

    /**
     * Returns the [Cell] at the specified [Position].
     *
     * @param position Position of the cell
     * @return Cell at the [Position]
     * @throws IllegalArgumentException if the position is not mapped to a [Cell].
     */
    fun getCell(position: Position): T {
        return requireNotNull(cells[position])
    }

    /**
     * Returns the [Cell] at the id.
     *
     * @param id ID of the [Cell] to return
     * @return the [Cell] at the specified id
     */
    fun getCell(id: Int): T {
        val p = cellPositions.getValue(id)
        return getCell(p)
    }
}
