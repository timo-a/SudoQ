package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.Sudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests
import java.nio.file.Path

open class PrettySudoku4Repo(typeRepo: SudokuTypeRepo4Tests = SudokuTypeRepo4Tests()) : PrettySudokuRepo(typeRepo) {

    private val type = typeRepo.read(SudokuTypes.standard4x4.ordinal)

    // playable

    fun readSudoku(path: Path, complexity: Complexity, id: Int): Sudoku {
        val file = getSudokuFile(path)
        val parser = ParserSudoku4()
        return parser.parseSudoku(file.readText(), type, complexity, id)
    }

    fun readSudoku(pattern: String, complexity: Complexity = Complexity.arbitrary, id: Int): Sudoku {
        val parser = ParserSudoku4()
        return parser.parseSudoku(pattern, type, complexity, id)
    }


    // solver

    fun readSolverSudoku(path: Path, complexity: Complexity): SolverSudoku {
        val file = getSudokuFile(path)
        val parser = ParserSolverSudoku4()
        return parser.parseSudoku(file.readText(), type, complexity)
    }

    fun readSolverSudoku(pattern: String, complexity: Complexity = Complexity.arbitrary): SolverSudoku {
        val type = typeRepo.read(SudokuTypes.standard4x4.ordinal)
        val parser = ParserSolverSudoku4()
        return parser.parseSudoku(pattern, type, complexity)
    }
}
