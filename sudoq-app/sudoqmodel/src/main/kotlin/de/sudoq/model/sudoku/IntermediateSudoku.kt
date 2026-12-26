package de.sudoq.model.sudoku

import de.sudoq.model.sudoku.sudokuTypes.SudokuType

abstract class IntermediateSudoku<T: ICell>(
    type: SudokuType,
    cells: HashMap<Position, T>, //todo why isn't this a [PositionMap]?)
    protected val cellPositions: MutableMap<Int, Position>
): AbstractSudoku<T>(type) {

    /** Eine Map, welche jeder Position des Sudokus ein Feld zuweist */
    var cells: HashMap<Position, T> = cells
        private set

    constructor(type: SudokuType) : this(type, PositionMap.Builder<Int>(type.size).build(), setOf())

    /**
     * All Cells are set as editable.
     *
     * @param type Type of the Sudoku
     * @param map A Map from Positions to solution values. Values in pre-filled Cells are negated. (actually bitwise negated)
     * @param setValues A Map from Position to whether the value is pre-filled.
     */
    constructor(type: SudokuType, map: PositionMap<Int>, setValues: Set<Position>)
            : this(type, HashMap(), HashMap()) {
        var cellIdCounter = 1

        // iterate over the constraints of the type and create the fields
        type.flatMap(Constraint::getPositions).distinct().forEach { position ->
            val solution = if (map.contains(position)) map[position] else null
            cells[position] = when {
                solution != null -> {
                    val editable = position !in setValues
                    createCell(cellIdCounter, type.numberOfSymbols, editable, solution)
                }
                else -> createEmptyCell(cellIdCounter, type.numberOfSymbols)
            }
            cellPositions[cellIdCounter++] = position
        }
    }

    abstract fun createCell(id: Int, numberOfSymbols: Int, editable: Boolean, solution: Int): T
    abstract fun createEmptyCell(id: Int, numberOfSymbols: Int): T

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