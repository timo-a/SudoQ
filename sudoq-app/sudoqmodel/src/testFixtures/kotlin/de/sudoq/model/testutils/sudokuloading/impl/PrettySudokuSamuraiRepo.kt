package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests
import java.nio.file.Path

open class PrettySudokuSamuraiRepo(typeRepo: SudokuTypeRepo4Tests = SudokuTypeRepo4Tests()) : PrettySudokuRepo(typeRepo) {

    private val type = typeRepo.read(SudokuTypes.samurai.ordinal)

    fun readSolverSudoku(path: Path, complexity: Complexity): SolverSudoku {
        val file = getSudokuFile(path)
        val parser = ParserSolverSudokuSamurai()
        return parser.parseSudoku(file.readText(), type, complexity)
    }

    fun readSolverSudoku(pattern: String, complexity: Complexity = Complexity.arbitrary): SolverSudoku {
        val parser = ParserSolverSudokuSamurai()
        return parser.parseSudoku(pattern, type, complexity)
    }
}
