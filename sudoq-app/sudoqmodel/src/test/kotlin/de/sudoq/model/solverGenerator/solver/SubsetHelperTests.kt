package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.solverGenerator.solver.helper.HiddenHelper
import de.sudoq.model.solverGenerator.solver.helper.SubsetHelper
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import org.amshove.kluent.`should be`
import org.amshove.kluent.`should be equal to`
import org.junit.jupiter.api.Test
import java.nio.file.Paths

class SubsetHelperTests : HiddenHelper(emptySudoku9x9(), 4, 0) {
    @Test
    fun testGetNextSubset() {
        for (i in intArrayOf(0, 1, 2, 3, 5, 7)) constraintSet.set(i)

        for (i in intArrayOf(0, 1, 2, 3)) currentSet.set(i)

        assert(
            super.level == 4 //just to be sure
        )

        evaluateGetNext()
    }


    fun evaluateGetNext() {
        do println(currentSet)
        while (getNextSubset())
    }


    @Test
    fun hiddenUpdateOne() {
        val pattern = """
            1 . 3 | 4 5 6 | 7 8 .
            4 . 5 | 6 7 8 | 1 3 .
            . 6 . | . . . | . . .
            ------+-------+------
            . . . | . . . | . . .
            . . . | . . . | . . .
            . . . | . . . | . . .
            ------+-------+------
            . . . | . . . | . . .
            . . . | . . . | . . .
            . . . | . . . | . . .
        """.trimIndent()
        val sudoku = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.standard9x9, Complexity.easy).apply { resetCandidates() }

        val helper: SubsetHelper = HiddenHelper(sudoku, 2, 22)
        helper.complexityScore `should be equal to` 22

        getCardinality(sudoku, 1, 0) `should be equal to` 2
        getCardinality(sudoku, 1, 1) `should be equal to` 2
        getCardinality(sudoku, 8, 1) `should be equal to` 2
        getCardinality(sudoku, 8, 1) `should be equal to` 2
        getCardinality(sudoku, 0, 2) `should be equal to` 4
        getCardinality(sudoku, 2, 2) `should be equal to` 4

        // Use helper 1 time to remove candidates 1 and 8 from Positions 0,2 and
        // 2,2
        helper.update(true)

        getCardinality(sudoku, 1, 0) `should be equal to` 2
        getCardinality(sudoku, 1, 1) `should be equal to` 2
        getCardinality(sudoku, 0, 2) `should be equal to` 2
        getCardinality(sudoku, 2, 2) `should be equal to` 2

        getCandidate(sudoku, 0, 2, 0) `should be` false
        getCandidate(sudoku, 0, 2, 2) `should be` false
        getCandidate(sudoku, 2, 2, 0) `should be` false
        getCandidate(sudoku, 2, 2, 2) `should be` false
    }

    @Test
    fun hiddenUpdateAll() {
        val pattern = """
            1 . 3 | 4 5 6 | 7 8 .
            4 . 5 | 6 7 8 | 1 3 .
            . 6 . | . . . | . . .
            ------+-------+------
            . . . | . . . | . . .
            . . . | . . . | . . .
            . . . | . . . | . . .
            ------+-------+------
            . . . | . . . | . . .
            . . . | . . . | . . .
            . . . | . . . | . . .
        """.trimIndent()
        val sudoku = sudokuLoadingService.readSolverSudoku(pattern, SudokuTypes.standard9x9, Complexity.easy).apply { resetCandidates() }

        val helper: SubsetHelper = HiddenHelper(sudoku, 2, 22)
        helper.complexityScore `should be equal to` 22

        getCardinality(sudoku, 1, 0) `should be equal to` 2
        getCardinality(sudoku, 1, 1) `should be equal to` 2
        getCardinality(sudoku, 8, 1) `should be equal to` 2
        getCardinality(sudoku, 8, 1) `should be equal to` 2
        getCardinality(sudoku, 0, 2) `should be equal to` 4
        getCardinality(sudoku, 2, 2) `should be equal to` 4

        while (helper.update(true));

        getCardinality(sudoku, 1, 0) `should be equal to` 2
        getCardinality(sudoku, 1, 1) `should be equal to` 2
        getCardinality(sudoku, 0, 2) `should be equal to` 2
        getCardinality(sudoku, 2, 2) `should be equal to` 2

        getCandidate(sudoku, 0, 2, 0) `should be` false
        getCandidate(sudoku, 0, 2, 2) `should be` false
        getCandidate(sudoku, 2, 2, 0) `should be` false
        getCandidate(sudoku, 2, 2, 2) `should be` false
    }

    companion object {
        private val sudokuLoadingService = SolverSudokuLoadingService()

        private fun emptySudoku9x9(): SolverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/9_empty_1.pretty"),
            Complexity.easy
        )

        fun getCardinality(s: SolverSudoku, x: Int, y: Int): Int {
            return s.getCurrentCandidates(Position[x, y]).cardinality()
        }

        fun getCandidate(s: SolverSudoku, x: Int, y: Int, candidate: Int): Boolean {
            return s.getCurrentCandidates(Position[x, y]).get(candidate)
        }
    }
}
