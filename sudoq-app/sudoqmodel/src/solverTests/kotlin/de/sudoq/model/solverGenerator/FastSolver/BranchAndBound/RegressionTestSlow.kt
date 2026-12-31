package de.sudoq.model.solverGenerator.FastSolver.BranchAndBound

import de.sudoq.model.solverGenerator.AmbiguityChecker.isAmbiguous
import de.sudoq.model.solverGenerator.FastSolver.DLX1.DLXSolver
import de.sudoq.model.solverGenerator.FastSolver.FastAmbiguityChecker
import de.sudoq.model.solverGenerator.FastSolver.FastSolver
import de.sudoq.model.solverGenerator.FastSolver.FastSolverFactory
import de.sudoq.model.solverGenerator.solver.Solver
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.testutils.sudokuloading.api.SudokuLoadingService
import org.amshove.kluent.`should be true`
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.nio.file.Path
import java.util.concurrent.TimeUnit

class RegressionTestSlow {

    private val sudokuLoadingService = SudokuLoadingService()

    @Test
    @Timeout(value = 6, unit = TimeUnit.MINUTES)
    fun test1() {
        val s = sudokuLoadingService.readSudoku(
            Path.of("sudokus/standard16x16/16_slow_1.pretty"),
            Complexity.arbitrary
        )

        println(" ambiguitychecker " + isAmbiguous(s))
        println("fambiguitychecker " + FastAmbiguityChecker.isAmbiguous2(s))
        println("fambiguitychecker " + FastAmbiguityChecker.isAmbiguous(s))

        val fs = FastSolverFactory.getSolver(s)
        val fast = fs.isAmbiguous
        println("fast ambiguous $fast")
        val solver = Solver(s)
        val cr = solver.validateDeprecated()
        println("solver validate $cr")
        val dlxsolver: FastSolver = DLXSolver(s)
        val dlx1 = dlxsolver.isAmbiguous

        println("dlx ambiguous $dlx1")
        val solverResult = Solver(s).solveAll(true, true, false)
        println("solver.solveall  $solverResult")
    }

    /**
     * Braucht ewig
     */
    @Test
    @Timeout(value = 6, unit = TimeUnit.MINUTES)
    fun test2_backtrack() {
        val sudoku = sudokuLoadingService.readSudoku(
            Path.of("sudokus/standard16x16/16_slow_2.pretty"),
            Complexity.arbitrary
        )

        val solver = Solver(sudoku)
        solver.solveAll(false, false, false)
    }

    /**
     * Braucht ewig
     *
     */
    @Test
    @Timeout(value = 6, unit = TimeUnit.MINUTES)
    fun test2_fastbacktrack() {
        val sudoku = sudokuLoadingService.readSudoku(
            Path.of("sudokus/standard16x16/16_slow_2.pretty"),
            Complexity.arbitrary
        )

        val solver = FastBranchAndBound(sudoku)
        solver.solveAll2()
    }

    /**
     * Braucht < 2s
     */
    @Test
    fun test2_dlx() {
        val sudoku = sudokuLoadingService.readSudoku(
            Path.of("sudokus/standard16x16/16_slow_2.pretty"),
            Complexity.arbitrary
        )
        val solver: FastSolver = DLXSolver(sudoku)
        solver.isAmbiguous.`should be true`()
    }

}
