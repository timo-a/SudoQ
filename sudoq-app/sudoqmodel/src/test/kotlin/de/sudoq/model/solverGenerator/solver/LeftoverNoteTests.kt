package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.solverGenerator.solver.helper.LeftoverNoteHelper
import de.sudoq.model.solvingAssistant.HintTypes
import de.sudoq.model.sudoku.AbstractSudokuWithCells
import de.sudoq.model.sudoku.Cell
import de.sudoq.model.sudoku.Sudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import org.amshove.kluent.invoking
import org.amshove.kluent.`should be`
import org.amshove.kluent.`should be equal to`
import org.amshove.kluent.`should throw`
import org.amshove.kluent.shouldHaveSize
import org.junit.jupiter.api.Test
import java.nio.file.Paths

/**
 * Created by timo on 17.03.17.
 */
internal class LeftoverNoteTests {

    private val sudokuLoadingService = SolverSudokuLoadingService()

    @Test
    fun illegalArgumentComplexity() {
        val solverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/9_empty_1.pretty"),
            Complexity.easy
        )
        invoking { LeftoverNoteHelper(solverSudoku, -1)
        } `should throw` IllegalArgumentException::class
    }

    @Test
    fun LeftoverTest() {
        //GIVEN
        val pattern = """
            ¹²³⁴ . | . .
            .    . | . .
            -------+----
            .    . | . .
            1    . | . .
        """.trimIndent()

        val ss = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.standard4x4)
        val loh = LeftoverNoteHelper(ss, 0)

        //WHEN
        val result = loh.update(true)

        //THEN
        result `should be` true
        loh.hintType `should be equal to` HintTypes.LeftoverNote
        loh.derivation!!.getActionList(map(ss)) shouldHaveSize 1
    }

    fun map(ss: SolverSudoku) : AbstractSudokuWithCells<Cell> {
        return Sudoku(0, 0, ss.sudokuType, Complexity.easy, de.sudoq.model.sudoku.map(ss.cells))
    }
}
