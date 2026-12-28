package de.sudoq.model.testutils.sudokuloading.api

import de.sudoq.model.solverGenerator.solver.SolverSudoku
import de.sudoq.model.sudoku.complexity.Complexity
import de.sudoq.model.sudoku.sudokuTypes.SudokuTypes
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudoku16Repo
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudoku4Repo
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudoku9Repo
import de.sudoq.model.testutils.sudokuloading.impl.PrettySudokuSamuraiRepo
import java.nio.file.Path

class SolverSudokuLoadingService {

    private val PRETTY_FILENAME_REGEX = Regex("""^(16|9|4|x|samurai)_.*_(\d+)\.pretty$""")

    private val type16x16Repo = PrettySudoku16Repo()

    private val type9x9Repo = PrettySudoku9Repo()

    private val type4x4Repo = PrettySudoku4Repo()

    private val typeSamuraiRepo = PrettySudokuSamuraiRepo()

    fun readSolverSudoku(path: Path, complexity: Complexity): SolverSudoku {
        val filename = path.fileName.toString()
        val matchResult = requireNotNull(PRETTY_FILENAME_REGEX.matchEntire(filename)) {
            "Filename '$filename' does not match expected pattern (16|9|4|x|samurai)_.*_<number>.pretty"
        }

        val (typeToken, numberToken) = matchResult.destructured
        return when (typeToken) {
            "9" -> type9x9Repo.readSolverSudoku(path, complexity)
            "16" -> type16x16Repo.readSolverSudoku(path, complexity)
            "4" -> type4x4Repo.readSolverSudoku(path, complexity)
            "samurai" -> typeSamuraiRepo.readSolverSudoku(path, complexity)
            "x" -> TODO("implement")
            else -> {
                throw NotImplementedError("sudoku type cannot be derived from $filename")
            }
        }
    }

    fun readSolverSudokuPattern(path: Path): String {
        val resourcePath = path.toString().replace('\\', '/')
        val inputStream = javaClass.classLoader.getResourceAsStream(resourcePath)
            ?: throw IllegalArgumentException("Resource not found: $resourcePath")
        return inputStream.bufferedReader().use { it.readText() }
    }

    @JvmOverloads
    fun readSolverSudoku(
        pattern: String,
        type: SudokuTypes,
        complexity: Complexity = Complexity.arbitrary
    ): SolverSudoku {
        return when (type) {
            SudokuTypes.standard9x9 -> type9x9Repo.readSolverSudoku(pattern, complexity)
            SudokuTypes.standard16x16 -> type16x16Repo.readSolverSudoku(pattern, complexity)
            SudokuTypes.standard4x4 -> type4x4Repo.readSolverSudoku(pattern, complexity)
            SudokuTypes.samurai -> typeSamuraiRepo.readSolverSudoku(pattern, complexity)
            else -> throw NotImplementedError("sudoku type $type is not implemented for pattern loading")
        }
    }
}
