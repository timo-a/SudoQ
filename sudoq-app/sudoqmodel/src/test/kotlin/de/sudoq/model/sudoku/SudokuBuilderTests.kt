package de.sudoq.model.sudoku

import de.sudoq.model.ports.persistence.ReadRepo
import de.sudoq.model.sudoku.sudokuTypes.SudokuType
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests
import org.amshove.kluent.invoking
import org.amshove.kluent.`should be`
import org.amshove.kluent.`should match all with`
import org.amshove.kluent.`should throw`
import org.junit.jupiter.api.Test

internal class SudokuBuilderTests {
    private val str: ReadRepo<SudokuType> = SudokuTypeRepo4Tests()

    var cell: Cell? = null

    @Test
    fun initialisation() = SudokuTypes.entries.forEach(::testBuildergeneric)

    private fun testBuildergeneric(t: SudokuTypes) {
        val type = str.read(t.ordinal)
        val sb = SudokuBuilderLegacy(t, str)
        type.validPositions.forEach { sb.addSolution(it, 0) }
        val sudoku = sb.build()
        sudoku.sudokuType.validPositions
            .map(sudoku::getCell)
            .`should match all with` { it.currentValue == Cell.EMPTYVAL }
    }

    @Test
    fun builderWithSolutions() {
        val type = str.read(SudokuTypes.standard9x9.ordinal)
        val sb = SudokuBuilderLegacy(SudokuTypes.standard9x9, str)
        type.validPositions.forEach { sb.addSolution(it, 0) }
        sb.addSolution(Position[0, 0], 5)
        sb.setFixed(Position[0, 0])
        sb.addSolution(Position[0, 1], 3)
        val s = sb.build()

        s.getCell(Position[0, 0]).solution `should be` 5
        s.getCell(Position[0, 0]).currentValue `should be` 5
        s.getCell(Position[0, 1]).solution `should be` 3
        s.getCell(Position[0, 1]).currentValue `should be` Cell.EMPTYVAL

        invoking { sb.addSolution(Position[1, 3], -5) } `should throw` IllegalArgumentException::class
        invoking { sb.addSolution(Position[1, 3], 9) } `should throw` IllegalArgumentException::class
    }
}
