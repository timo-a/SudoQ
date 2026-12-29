package de.sudoq.model.testutils.sudokuloading.impl

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.api.SudokuTypeRepo4Tests
import java.nio.file.Path

open class PrettySudoku16Repo(typeRepo: SudokuTypeRepo4Tests = SudokuTypeRepo4Tests()) : PrettySudokuRepo(typeRepo) {

    fun readSolverSudoku(path: Path, complexity: Complexity): SolverSudoku {
        val type = typeRepo.read(SudokuTypes.standard16x16.ordinal)

        val file = getSudokuFile(path)
        val parser = ParserSolverSudoku16()
        return parser.parseSudoku(file.readText(), type, complexity)
    }
}
