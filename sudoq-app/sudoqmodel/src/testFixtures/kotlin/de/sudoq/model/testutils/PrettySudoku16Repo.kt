package de.sudoq.model.testutils

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import java.nio.file.Path

open class PrettySudoku16Repo(typeRepo: SudokuTypeRepo4Tests = SudokuTypeRepo4Tests()) : PrettySudokuRepo(typeRepo) {

    private val PRETTY_FILENAME_REGEX = Regex("""^(16|9|x)_.*_(\d+)\.pretty$""")

    fun readSolverSudoku(path: Path, complexity: Complexity): SolverSudoku {
        val filename = path.fileName.toString()
        val matchResult = requireNotNull(PRETTY_FILENAME_REGEX.matchEntire(filename)) {
            "Filename '$filename' does not match expected pattern (16|9|x)_.*_<number>.pretty"
        }

        val (typeToken, numberToken) = matchResult.destructured
        val typeE: SudokuTypes = when (typeToken) {
            "9" -> SudokuTypes.standard9x9
            "16" -> SudokuTypes.standard16x16
            "x" -> SudokuTypes.Xsudoku
            else -> {
                throw NotImplementedError("Type $filename not implemented")
            }
        }
        val type = typeRepo.read(typeE.ordinal)

        val file = getSudokuFile(path)
        when (typeE) {
            SudokuTypes.standard16x16 -> {
                val parser = ParserSolverSudoku16()
                return parser.parseSudoku(file, type, complexity)
            }
            else -> TODO("other types not implemented yet")
        }
    }
}
