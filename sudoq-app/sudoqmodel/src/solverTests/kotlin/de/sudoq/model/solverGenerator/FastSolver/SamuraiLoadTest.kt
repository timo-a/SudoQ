package de.sudoq.model.solverGenerator.FastSolver

import de.sudoq.model.solverGenerator.FastSolver.DLX2.SamuraiSolver
import de.sudoq.model.sudoku.Position
import de.sudoq.model.sudoku.PositionMap
import de.sudoq.model.sudoku.SudokuBuilderLegacy
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.testutils.sudokuloading.api.SolverSudokuLoadingService
import org.amshove.kluent.`should be true`
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.nio.file.Paths
import java.util.stream.Stream

class SamuraiLoadTest {

    //test was migrated from existing one
    //todo write test that solves single samurai sudoku to verify that that works
    //todo loop through all types to see if all sudokus in the assets are solvable, but how often do you need to run these (once before any release?), what is the purpose?
    private val solverSudokuLoadingService = SolverSudokuLoadingService()

    @ParameterizedTest
    @MethodSource("providePaths")
    fun samurai(path: String) {
        val s = solverSudokuLoadingService.readSolverSudoku(Paths.get(path), Complexity.arbitrary)
        val fs = SamuraiSolver(s)
        fs.hasSolution().`should be true`()

        val solution: PositionMap<Int>  = fs.getSolutions()
        val sub = SudokuBuilderLegacy(s.sudokuType)
        for( p: Position in s.sudokuType.validPositions) {
            sub.addSolution(p, solution[p])
        }
        val sudoku = sub.build()
        for (p: Position in sudoku.sudokuType.validPositions) {
            val f = sudoku.getCell(p)
            f.currentValue = f.solution
        }
        println(sudoku)
    }

    companion object{
        @JvmStatic
        fun providePaths(): Stream<Arguments> {
            return cartesianProduct(
                listOf("easy", "medium", "difficult", "infernal"),
                (1..10).toList()
            ).stream()
                .map { (c, i) -> Arguments.of("sudokus/samurai/assets/samurai_${c}_$i.pretty") }
        }

        fun <A, B> cartesianProduct(listA: List<A>, listB: List<B>): List<Pair<A, B>> =
            listA.flatMap { a -> listB.map { b -> a to b } }
    }
}
