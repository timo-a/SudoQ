package de.sudoq.model.solverGenerator.solver

import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import org.amshove.kluent.`should be`
import org.junit.jupiter.api.Test
import java.nio.file.Paths

internal class SolverRegressionTests {
    private val sudokuLoadingService = SolverSudokuLoadingService()

    @Test
    fun regression1on9x9() {
        val solverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/9_regression_1.pretty"),
            Complexity.arbitrary
        )
        val solver = Solver(solverSudoku, Complexity.arbitrary)

        solver.solveAll(true, false, false)
        println(solver.solutions)
        println(solver.hintCountString)
    }

    @Test
    fun samurai1() {
        val solverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/samurai_regression2_1.pretty"),
            Complexity.arbitrary
        )
        val solver = Solver(solverSudoku, Complexity.arbitrary)
        solver.solveAll(true, false, false) `should be` true
    }

    @Test
    fun samurai1MoreSolutions() {
        val solverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/samurai_regression2_2.pretty"),
            Complexity.arbitrary
        )
        val solver = Solver(solverSudoku, Complexity.arbitrary)
        //lockedCandidates column 8 and the extension below
        solver.solverSudoku.getCurrentCandidates(Position[8, 10]).clear(3)

        solver.solveAll(true, false, true) `should be` true
    }

    /**
     * reduce regression to just the top left 9x9 board
     */
    @Test
    fun samurai1SubBoardA() {
        val solverSudoku = sudokuLoadingService.readSolverSudoku(
            Paths.get("persistence/solversudoku/9_samurai1SubBoardA_1.pretty"),
            Complexity.arbitrary
        )
        val solver = Solver(solverSudoku, Complexity.arbitrary)
        solver.solveAll(true, false, false) `should be` true
    }

    companion object {
        private const val PRINT_SOLUTIONS = false
    }
}
