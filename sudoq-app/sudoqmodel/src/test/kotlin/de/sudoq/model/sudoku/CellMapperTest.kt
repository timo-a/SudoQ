package de.sudoq.model.sudoku

import org.amshove.kluent.`should be equal to`
import org.junit.jupiter.api.Test

class CellMapperTest {

    @Test
    fun `should pass value to cell with optional`() {
        //given
        val cell = Cell(true, 1, 0, 4)
        cell.currentValue = 2

        //when
        val cellWithOptionalSolution : CellWithOptionalSolution = cell.toCellWithOptionalSolution()

        //then
        cellWithOptionalSolution.currentValue `should be equal to` 2
    }

    @Test
    fun `should pass value to cell`() {
        //given
        val cellWithOptionalSolution = CellWithOptionalSolution(true, 1, 0, 4)
        cellWithOptionalSolution.currentValue = 2

        //when
        val cell : Cell = cellWithOptionalSolution.toCell()

        //then
        cell.currentValue `should be equal to` 2
    }

}